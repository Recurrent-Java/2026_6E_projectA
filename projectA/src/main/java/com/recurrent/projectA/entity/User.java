package com.recurrent.projectA.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * ユーザー
 */
@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

	// ユーザーID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id")
	private Integer userId;

	// ユーザー名
	@Column(name = "user_name")
	private String userName;

	// メール
	private String email;

	// パスワード
	private String password;

	// 郵便番号
	@Column(name = "postal_code")
	private String postalCode;

	// 都道府県
	private String prefecture;

	// 市町村
	private String city;

	// 番地・建物名・部屋番号
	@Column(name = "address_line")
	private String addressLine;

	// 電話番号
	private String phone;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
	
	// 削除フラグ
	@Column(name = "is_deleted", nullable = false)
	private Boolean isDeleted = false;

	// 削除日時
	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;
}