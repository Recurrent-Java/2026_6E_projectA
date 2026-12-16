package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Ingredient;

public interface IngredientRepository
        extends JpaRepository<Ingredient, Integer> {

}