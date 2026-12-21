package com.recurrent.projectA.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * 食材
 */
@Entity
@Table(name = "ingredients")
@Getter
@Setter
public class Ingredient {

	// 食材ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ingredient_id")
	private Integer ingredientId;

	// 食材名
	@Column(name = "ingredient_name")
	private String ingredientName;

	// 食材カテゴリID
	@ManyToOne
	@JoinColumn(name = "ingredient_category_id")
	private IngredientCategoryMaster ingredientCategory;

	// 在庫数
	@Column(name = "stock_quantity")
	private Integer stockQuantity;

	// カロリー
	@Column(name = "calories")
	private Integer calories;

	// 画像ファイル名
	@Column(name = "image_file_name")
	private String imageFileName;

	// コメント
	private String comment;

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
