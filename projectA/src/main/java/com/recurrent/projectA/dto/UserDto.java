package com.recurrent.projectA.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * ユーザー情報を管理するDTOクラス
 */
@Getter
@Setter
public class UserDto {

	// ユーザーID
	private Integer userId;

	// ユーザー名
	private String userName;

	// メールアドレス
	private String email;

	// パスワード
	private String password;

	// パスワード確認
	private String passwordConfirmation;

	// 郵便番号
	private String postalCode;

	// 都道府県
	private String prefecture;

	// 市町村
	private String city;

	// 番地・建物名・部屋番号
	private String addressLine;

	// 電話番号
	private String phone;
}