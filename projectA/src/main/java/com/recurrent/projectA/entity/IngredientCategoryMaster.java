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
 * 食材カテゴリマスタ
 */
@Entity
@Table(name = "ingredient_category_master")
@Getter
@Setter
public class IngredientCategoryMaster {

	// 食材カテゴリID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ingredient_category_id")
	private Integer ingredientCategoryId;

	// 食材カテゴリ名
	@Column(name = "ingredient_category_name")
	private String ingredientCategoryName;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}