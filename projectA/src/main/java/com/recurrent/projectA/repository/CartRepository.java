package com.recurrent.projectA.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Integer> {

    // 会員IDからカートを取得
    Optional<Cart> findByUser_UserId(Integer userId);

}