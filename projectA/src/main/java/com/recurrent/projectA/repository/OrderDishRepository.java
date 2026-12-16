package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.OrderDish;

public interface OrderDishRepository
                extends JpaRepository<OrderDish, Integer> {

}