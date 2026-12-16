package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Order;

public interface OrderRepository
        extends JpaRepository<Order, Integer> {

}