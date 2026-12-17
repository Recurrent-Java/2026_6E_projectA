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
 * アレルゲンマスタ
 */
@Entity
@Table(name = "allergen_master")
@Getter
@Setter
public class AllergenMaster {

	// アレルゲンID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "allergen_id")
	private Integer allergenId;

	// アレルゲン名
	@Column(name = "allergen_name")
	private String allergenName;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}