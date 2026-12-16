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
 * 管理者
 */
@Entity
@Table(name = "administrators")
@Getter
@Setter
public class Administrator {

	// 管理者ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "administrator_id")
	private Integer administratorId;

	// 管理者名
	@Column(name = "administrator_name")
	private String administratorName;

	// メール
	private String email;

	// パスワード
	private String password;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}