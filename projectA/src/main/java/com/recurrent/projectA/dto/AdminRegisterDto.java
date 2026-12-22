package com.recurrent.projectA.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * 管理者登録用DTO
 */
@Getter
@Setter
public class AdminRegisterDto {

    // 氏名
	@NotBlank(message = "管理者名を入力してください。")
    @Size(max = 50, message = "管理者名は50文字以内で入力してください。")
    private String name;

    // メールアドレス
    @NotBlank(message = "メールアドレスを入力してください。")
    @Email(message = "正しいメールアドレスを入力してください。")
    @Size(max = 100, message = "メールアドレスは100文字以内で入力してください。")
    private String email;

    // パスワード
    @NotBlank(message = "パスワードを入力してください。")
    @Size(min = 8, max = 100,
          message = "パスワードは8文字以上100文字以内で入力してください。")
    private String password;

    // 確認用パスワード
    @NotBlank(message = "確認用パスワードを入力してください。")
    private String confirmPassword;

}