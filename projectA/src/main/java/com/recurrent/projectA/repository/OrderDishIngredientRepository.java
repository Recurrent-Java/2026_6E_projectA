package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.OrderDishIngredient;

public interface OrderDishIngredientRepository
		extends JpaRepository<OrderDishIngredient, Integer> {

	List<OrderDishIngredient> findByOrderDish_OrderDishId(Integer orderDishId);
}