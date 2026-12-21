package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.CartDishIngredient;

public interface CartDishIngredientRepository
        extends JpaRepository<CartDishIngredient, Integer> {

    // カート料理IDから食材一覧を取得
    List<CartDishIngredient> findByCartDish_CartDishId(Integer cartDishId);

    // カート料理IDに紐づく食材を削除
    void deleteByCartDish_CartDishId(Integer cartDishId);

}