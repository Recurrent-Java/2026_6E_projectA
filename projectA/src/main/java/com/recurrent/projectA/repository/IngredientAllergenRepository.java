package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.recurrent.projectA.entity.IngredientAllergen;

public interface IngredientAllergenRepository extends JpaRepository<IngredientAllergen, Integer> {

    List<IngredientAllergen> findByIngredient_IngredientId(Integer ingredientId);

    void deleteByIngredient_IngredientId(Integer ingredientId);
    
    //　アレルギー検索
    @Query(value = "SELECT allergen_id FROM ingredient_allergens WHERE ingredient_id = :ingredientId", nativeQuery = true)
    List<Integer> findAllergenIdsByIngredientId(@Param("ingredientId") Integer ingredientId);
}