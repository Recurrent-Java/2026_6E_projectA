package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Cart;

public interface CartRepository
        extends JpaRepository<Cart, Integer> {

}