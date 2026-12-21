package com.recurrent.projectA.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVCの設定を管理するクラス。
 *
 * 商品画像の保存先ディレクトリを直接参照することで、
 * アップロードした画像を再起動せずに表示できるようにする。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // 画像ファイルの保存先
    private static final Path IMAGE_DIRECTORY = Paths.get(
            "src/main/resources/static/images").toAbsolutePath().normalize();

    /**
     * 静的リソースの参照先を設定する。
     *
     * @param registry リソースハンドラの登録情報
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // 画像ディレクトリのURIを取得
        String imageLocation = IMAGE_DIRECTORY.toUri().toString();

        // ディレクトリの末尾にスラッシュを付与
        if (!imageLocation.endsWith("/")) {
            imageLocation += "/";
        }

        // 画像ファイルの参照先を設定
        registry.addResourceHandler("/images/**")
                .addResourceLocations(
                        imageLocation,
                        "classpath:/static/images/");
    }
}