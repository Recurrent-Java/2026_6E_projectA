package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.IngredientAllergen;

public interface IngredientAllergenRepository extends JpaRepository<IngredientAllergen, Integer> {

    List<IngredientAllergen> findByIngredient_IngredientId(Integer ingredientId);

    void deleteByIngredient_IngredientId(Integer ingredientId);
}