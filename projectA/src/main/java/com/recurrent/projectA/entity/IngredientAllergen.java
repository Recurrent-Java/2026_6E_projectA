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
 * 食材アレルゲン
 */
@Entity
@Table(name = "ingredient_allergens")
@Getter
@Setter
public class IngredientAllergen {

	// 食材アレルゲンID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ingredient_allergen_id")
	private Integer ingredientAllergenId;

	// 食材ID
	@ManyToOne
	@JoinColumn(name = "ingredient_id")
	private Ingredient ingredient;

	// アレルゲンID
	@ManyToOne
	@JoinColumn(name = "allergen_id")
	private AllergenMaster allergen;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}