package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.CartDish;

public interface CartDishRepository
        extends JpaRepository<CartDish, Integer> {

    // カートIDから料理一覧を取得
    List<CartDish> findByCart_CartIdOrderByCartDishIdAsc(Integer cartId);

    // カートIDに紐づく料理を削除
    void deleteByCart_CartId(Integer cartId);

}