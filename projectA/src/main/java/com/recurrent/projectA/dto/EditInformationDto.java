package com.recurrent.projectA.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * 会員情報修正用DTO
 */
@Getter
@Setter
public class EditInformationDto {

    // ユーザー名
    @NotBlank(message = "ユーザー名を入力してください。")
    @Size(max = 50, message = "ユーザー名は50文字以内で入力してください。")
    private String userName;

    // メールアドレス
    @NotBlank(message = "メールアドレスを入力してください。")
    @Email(message = "正しいメールアドレスを入力してください。")
    @Size(max = 100, message = "メールアドレスは100文字以内で入力してください。")
    private String email;

    // 電話番号
    @NotBlank(message = "電話番号を入力してください。")
    @Size(max = 15, message = "電話番号は15文字以内で入力してください。")
    @Pattern(regexp = "^0\\d{1,4}-?\\d{1,4}-?\\d{3,4}$", message = "正しい電話番号を入力してください。")
    private String phone;

    // 郵便番号
    @NotBlank(message = "郵便番号を入力してください。")
    @Pattern(regexp = "^\\d{3}-?\\d{4}$", message = "郵便番号は123-4567または1234567の形式で入力してください。")
    private String postalCode;

    // 都道府県
    @NotBlank(message = "都道府県を入力してください。")
    @Size(max = 10, message = "都道府県は10文字以内で入力してください。")
    private String prefecture;

    // 市町村
    @NotBlank(message = "市町村を入力してください。")
    @Size(max = 50, message = "市町村は50文字以内で入力してください。")
    private String city;

    // 番地・建物名
    @NotBlank(message = "住所を入力してください。")
    @Size(max = 255, message = "住所は255文字以内で入力してください。")
    private String addressLine;
}