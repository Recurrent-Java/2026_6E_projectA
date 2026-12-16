package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.CartDish;

public interface CartDishRepository
                extends JpaRepository<CartDish, Integer> {

}