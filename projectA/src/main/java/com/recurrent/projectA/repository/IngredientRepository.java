package com.recurrent.projectA.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.entity.Ingredient;

public interface IngredientRepository
		extends JpaRepository<Ingredient, Integer> {

	// 食材を全件取得する（削除済みを含む）
	List<Ingredient> findAll();

	// 削除されていない食材を全件取得する
	List<Ingredient> findAllByIsDeletedFalse();

	// 指定された食材カテゴリIDに紐づく削除されていない食材を全件取得する
	List<Ingredient> findByIngredientCategory_IngredientCategoryIdAndIsDeletedFalse(
			Integer ingredientCategoryId);

	// 指定された食材IDの食材を取得する（削除済みを含む）
	Optional<Ingredient> findById(Integer ingredientId);

	// 指定された食材IDの削除されていない食材を取得する
	Optional<Ingredient> findByIngredientIdAndIsDeletedFalse(
			Integer ingredientId);

	// 指定された食材IDの食材を論理削除する
	@Transactional
	@Modifying
	@Query("""
			UPDATE Ingredient i
			SET i.isDeleted = true,
			    i.deletedAt = CURRENT_TIMESTAMP
			WHERE i.ingredientId = :ingredientId
			  AND i.isDeleted = false
			""")
	int logicalDeleteById(@Param("ingredientId") Integer ingredientId);

	// 指定された食材IDの食材の論理削除を解除する
	@Transactional
	@Modifying
	@Query("""
			UPDATE Ingredient i
			SET i.isDeleted = false,
			    i.deletedAt = NULL
			WHERE i.ingredientId = :ingredientId
			  AND i.isDeleted = true
			""")
	int restoreById(@Param("ingredientId") Integer ingredientId);
}