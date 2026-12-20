package com.recurrent.projectA.service;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 商品画像の管理を行うServiceクラス。
 *
 * スープおよび食材の画像ファイルを保存する。
 * 同名のファイルが存在する場合は連番を付与する。
 */
@Service
public class ProductImageService {

    // ログ出力
    private static final Logger logger = LoggerFactory.getLogger(ProductImageService.class);

    // 画像ファイルの保存先
    private static final Path IMAGE_DIRECTORY = Paths.get(
            "src/main/resources/static/images").toAbsolutePath().normalize();

    // 最大ファイルサイズ（5MB）
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    // アップロード可能な拡張子
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp");

    /**
     * 画像ファイルを保存する。
     *
     * @param imageFile アップロードされた画像ファイル
     * @return 保存後の画像ファイル名
     */
    public String saveImage(MultipartFile imageFile) {

        // 画像が選択されていない場合
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        // ファイルサイズのチェック
        if (imageFile.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "画像ファイルは5MB以内にしてください。");
        }

        // 元のファイル名を取得
        String originalFileName = imageFile.getOriginalFilename();

        // ファイル名のチェック
        if (originalFileName == null
                || originalFileName.isBlank()
                || !originalFileName.matches(
                        "(?i)^[a-z0-9_-]+\\.(png|jpg|jpeg|webp)$")) {

            throw new IllegalArgumentException(
                    "画像ファイル名を正しく指定してください。");
        }

        // ファイル名と拡張子を分割
        int dotIndex = originalFileName.lastIndexOf(".");

        String baseName = originalFileName.substring(0, dotIndex);

        String extension = originalFileName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);

        // 拡張子のチェック
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "PNG・JPG・JPEG・WEBP形式の画像を選択してください。");
        }

        try {

            // 画像ファイルの内容を取得
            byte[] imageData = imageFile.getBytes();

            // 実際のファイルサイズをチェック
            if (imageData.length > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                        "画像ファイルは5MB以内にしてください。");
            }

            // 画像ファイルの識別情報をチェック
            if (!isValidImageFormat(imageData, extension)) {
                throw new IllegalArgumentException(
                        "画像ファイルの形式が正しくありません。");
            }

            // 保存先ディレクトリを作成
            Files.createDirectories(IMAGE_DIRECTORY);

            // 保存ファイル名を設定
            String fileName = baseName + "." + extension;

            // 重複時に使用する連番
            int sequence = 1;

            while (true) {

                // DBのファイル名カラムの最大文字数をチェック
                if (fileName.length() > 255) {
                    throw new IllegalArgumentException(
                            "画像ファイル名が長すぎます。");
                }

                // 保存先ファイルパスを生成
                Path filePath = IMAGE_DIRECTORY.resolve(fileName);

                try {

                    // 既存ファイルを上書きせずに保存
                    Files.write(
                            filePath,
                            imageData,
                            java.nio.file.StandardOpenOption.CREATE_NEW,
                            java.nio.file.StandardOpenOption.WRITE);

                    return fileName;

                } catch (FileAlreadyExistsException e) {

                    // 同名ファイルが存在する場合は連番を付与
                    fileName = baseName + "_" + sequence
                            + "." + extension;

                    sequence++;
                }
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "画像ファイルの保存に失敗しました。",
                    e);
        }
    }

    /**
     * 指定された画像ファイルが存在するか確認する。
     *
     * @param imageFileName 画像ファイル名
     * @return 存在する場合はtrue
     */
    public boolean existsImage(String imageFileName) {

        // ファイル名のチェック
        if (imageFileName == null
                || imageFileName.isBlank()
                || !imageFileName.matches(
                        "(?i)^[a-z0-9_-]+\\.(png|jpg|jpeg|webp)$")) {

            return false;
        }

        // 画像ファイルの存在チェック
        return Files.isRegularFile(
                IMAGE_DIRECTORY.resolve(imageFileName));
    }

    /**
     * ファイルの識別情報と拡張子が一致するか確認する。
     *
     * @param imageData 画像ファイルのバイトデータ
     * @param extension 拡張子
     * @return 一致する場合はtrue
     */
    private boolean isValidImageFormat(
            byte[] imageData,
            String extension) {

        switch (extension) {

            case "png":

                // PNG形式の識別情報
                return imageData.length >= 8
                        && (imageData[0] & 0xFF) == 0x89
                        && imageData[1] == 0x50
                        && imageData[2] == 0x4E
                        && imageData[3] == 0x47
                        && imageData[4] == 0x0D
                        && imageData[5] == 0x0A
                        && imageData[6] == 0x1A
                        && imageData[7] == 0x0A;

            case "jpg":
            case "jpeg":

                // JPEG形式の識別情報
                return imageData.length >= 3
                        && (imageData[0] & 0xFF) == 0xFF
                        && (imageData[1] & 0xFF) == 0xD8
                        && (imageData[2] & 0xFF) == 0xFF;

            case "webp":

                // WEBP形式の識別情報
                return imageData.length >= 12
                        && imageData[0] == 'R'
                        && imageData[1] == 'I'
                        && imageData[2] == 'F'
                        && imageData[3] == 'F'
                        && imageData[8] == 'W'
                        && imageData[9] == 'E'
                        && imageData[10] == 'B'
                        && imageData[11] == 'P';

            default:

                return false;
        }
    }

    /**
     * 指定された画像ファイルを削除する。
     *
     * DB登録・更新処理がロールバックされた場合に、
     * 新しく保存した画像ファイルを削除するために使用する。
     *
     * @param imageFileName 削除対象の画像ファイル名
     */
    public void deleteImage(String imageFileName) {

        // ファイル名のチェック
        if (imageFileName == null
                || imageFileName.isBlank()
                || !imageFileName.matches(
                        "(?i)^[a-z0-9_-]+\\.(png|jpg|jpeg|webp)$")) {

            return;
        }

        // デフォルト画像は削除対象外
        if ("no_image.png".equalsIgnoreCase(imageFileName)) {
            return;
        }

        // 削除対象のファイルパスを取得
        Path filePath = IMAGE_DIRECTORY
                .resolve(imageFileName)
                .normalize();

        // 保存先ディレクトリのチェック
        if (!filePath.startsWith(IMAGE_DIRECTORY)) {
            return;
        }

        try {

            // 画像ファイルが存在する場合は削除
            Files.deleteIfExists(filePath);

        } catch (IOException | SecurityException e) {

            // 画像ファイルの削除失敗をログに出力
            logger.error(
                    "画像ファイルの削除に失敗しました: {}",
                    imageFileName,
                    e);
        }
    }
}