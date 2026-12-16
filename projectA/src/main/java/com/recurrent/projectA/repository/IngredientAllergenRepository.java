package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.IngredientAllergen;

public interface IngredientAllergenRepository
                extends JpaRepository<IngredientAllergen, Integer> {

}