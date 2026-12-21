package com.recurrent.projectA.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.dto.UserDto;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.UserRepository;

/**
 * ユーザー情報を管理するServiceクラス。
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * コンストラクタインジェクション
     *
     * @param userRepository
     * @param passwordEncoder
     */
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 会員登録時の入力チェックを行う。
     *
     * @param userDto ユーザーDTO
     * @return エラーメッセージ（正常時はnull）
     */
    public String validateUser(UserDto userDto) {

        // メールアドレスの入力チェック
        if (userDto.getEmail() == null
                || userDto.getEmail().isBlank()) {
            return "メールアドレスを入力してください。";
        }

        // メールアドレスの重複チェック
        if (userRepository.existsByEmail(userDto.getEmail())) {
            return "このメールアドレスは既に登録されています。";
        }

        // パスワードの入力チェック
        if (userDto.getPassword() == null
                || userDto.getPassword().isBlank()) {
            return "パスワードを入力してください。";
        }

        // パスワードの一致チェック
        if (!userDto.getPassword().equals(
                userDto.getPasswordConfirmation())) {
            return "パスワードが一致していません。";
        }

        return null;
    }

    /**
     * ユーザー情報を登録する。
     *
     * @param userDto ユーザーDTO
     * @return 登録後のユーザーDTO
     */
    @Transactional
    public UserDto registerUser(UserDto userDto) {

        // ユーザーEntityを生成
        User user = new User();

        // DTOからEntityへ情報を設定
        user.setUserName(userDto.getUserName());
        user.setEmail(userDto.getEmail());
        user.setPassword(
                passwordEncoder.encode(userDto.getPassword()));
        user.setPostalCode(userDto.getPostalCode());
        user.setPrefecture(userDto.getPrefecture());
        user.setCity(userDto.getCity());
        user.setAddressLine(userDto.getAddressLine());
        user.setPhone(userDto.getPhone());

        // ユーザー情報をDBに登録
        User savedUser = userRepository.save(user);

        // 登録後のユーザーDTOを生成
        UserDto registeredUserDto = new UserDto();

        // EntityからDTOへ情報を設定
        registeredUserDto.setUserId(savedUser.getUserId());
        registeredUserDto.setUserName(savedUser.getUserName());
        registeredUserDto.setEmail(savedUser.getEmail());
        registeredUserDto.setPostalCode(savedUser.getPostalCode());
        registeredUserDto.setPrefecture(savedUser.getPrefecture());
        registeredUserDto.setCity(savedUser.getCity());
        registeredUserDto.setAddressLine(savedUser.getAddressLine());
        registeredUserDto.setPhone(savedUser.getPhone());

        // 登録後のユーザーDTOを返却
        return registeredUserDto;
    }

    /**
     * 会員情報を更新する。
     *
     * @param userDto 修正された会員情報
     * @param userId ログイン中のユーザーID
     * @return 更新後のユーザー情報
     */
    @Transactional
    public User updateUser(UserDto userDto, Integer userId) {

        // 退会していないユーザーを取得
        User user = userRepository
                .findByUserIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません。"));

        // メールアドレスの入力チェック
        if (userDto.getEmail() == null
                || userDto.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "メールアドレスを入力してください。");
        }

        // 他の会員とのメールアドレス重複チェック
        if (userRepository.existsByEmailAndUserIdNot(
                userDto.getEmail(), userId)) {
            throw new IllegalArgumentException(
                    "このメールアドレスは既に使用されています。");
        }

        // 会員情報を更新
        user.setUserName(userDto.getUserName());
        user.setEmail(userDto.getEmail());
        user.setPhone(userDto.getPhone());
        user.setPostalCode(userDto.getPostalCode());
        user.setPrefecture(userDto.getPrefecture());
        user.setCity(userDto.getCity());
        user.setAddressLine(userDto.getAddressLine());

        // DBに保存
        return userRepository.save(user);
    }

    /**
     * パスワードを変更する。
     *
     * @param userId ログイン中のユーザーID
     * @param currentPassword 現在のパスワード
     * @param newPassword 新しいパスワード
     */
    @Transactional
    public void changePassword(
            Integer userId,
            String currentPassword,
            String newPassword) {

        // 退会していないユーザーを取得
        User user = userRepository
                .findByUserIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "会員情報が見つかりません。"));

        // 現在のパスワードを確認
        if (currentPassword == null
                || !passwordEncoder.matches(
                        currentPassword,
                        user.getPassword())) {

            throw new IllegalArgumentException(
                    "現在のパスワードが正しくありません。");
        }

        // 新しいパスワードの入力チェック
        if (newPassword == null || newPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "新しいパスワードを入力してください。");
        }

        // 新しいパスワードをハッシュ化
        String encodedPassword = passwordEncoder.encode(newPassword);

        // パスワードを更新
        user.setPassword(encodedPassword);

        // DBに保存
        userRepository.save(user);
    }
    
    /**
     * 指定されたユーザーを退会させる。
     *
     * @param userId ユーザーID
     * @return 退会処理の成否
     */
    @Transactional
    public boolean withdrawUser(Integer userId) {

        // ユーザーIDの入力チェック
        if (userId == null || userId <= 0) {
            return false;
        }

        // ユーザーの論理削除
        int result = userRepository.logicalDeleteById(userId);

        // 退会処理の結果を返却
        return result > 0;
    }

}