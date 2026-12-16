package com.recurrent.projectA.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * カート料理食材
 */
@Entity
@Table(name = "cart_dish_ingredients")
@Getter
@Setter
public class CartDishIngredient {

    // カート料理食材ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_dish_ingredient_id")
    private Integer cartDishIngredientId;

    // カート料理ID
    @ManyToOne
    @JoinColumn(name = "cart_dish_id")
    private CartDish cartDish;

    // 食材ID
    @ManyToOne
    @JoinColumn(name = "ingredient_id")
    private Ingredient ingredient;

    // 数量
    private Integer quantity;

    // 単価
    @Column(name = "unit_price")
    private Integer unitPrice;

    // 作成日時
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 更新日時
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}