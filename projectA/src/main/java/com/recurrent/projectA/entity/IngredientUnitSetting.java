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
 * 食材基本単位設定
 */
@Entity
@Table(name = "ingredient_unit_settings")
@Getter
@Setter
public class IngredientUnitSetting {

	// 設定ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "setting_id")
	private Integer settingId;

	// 基本数量
	@Column(name = "unit_weight")
	private Integer unitWeight;

	// 基本価格
	@Column(name = "unit_price")
	private Integer unitPrice;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}