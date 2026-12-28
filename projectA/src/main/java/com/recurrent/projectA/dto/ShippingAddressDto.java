
package com.recurrent.projectA.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * 配送先情報を管理するDTOクラス
 */
@Getter
@Setter
public class ShippingAddressDto {

    // お名前
    @NotBlank(message = "お名前を入力してください。")
    @Size(max = 50, message = "お名前は50文字以内で入力してください。")
    private String name;

    // 電話番号
    @NotBlank(message = "電話番号を入力してください。")
    @Size(max = 15, message = "電話番号は15文字以内で入力してください。")
    @Pattern(
        regexp = "^0\\d{1,4}-?\\d{1,4}-?\\d{3,4}$",
        message = "正しい電話番号を入力してください。"
    )
    private String phone;

    // 郵便番号
    @NotBlank(message = "郵便番号を入力してください。")
    @Pattern(
        regexp = "^\\d{3}-?\\d{4}$",
        message = "郵便番号は123-4567または1234567の形式で入力してください。"
    )
    private String postalCode;

    // 都道府県
    @NotBlank(message = "都道府県を入力してください。")
    @Size(max = 10, message = "都道府県は10文字以内で入力してください。")
    private String prefecture;

    // 市区町村
    @NotBlank(message = "市区町村を入力してください。")
    @Size(max = 50, message = "市区町村は50文字以内で入力してください。")
    private String city;

    // 番地・建物名
    @NotBlank(message = "住所を入力してください。")
    @Size(max = 255, message = "住所は255文字以内で入力してください。")
    private String address;

}

