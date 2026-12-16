package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.CartDishIngredient;

public interface CartDishIngredientRepository
                extends JpaRepository<CartDishIngredient, Integer> {

}