package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Ingredient;

public interface IngredientRepository
        extends JpaRepository<Ingredient, Integer> {

    List<Ingredient> findByIngredientCategory_IngredientCategoryId(
            Integer ingredientCategoryId);
}