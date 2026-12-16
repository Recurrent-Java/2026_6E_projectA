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
 * 注文料理食材
 */
@Entity
@Table(name = "order_dish_ingredients")
@Getter
@Setter
public class OrderDishIngredient {

    // 注文料理食材ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_dish_ingredient_id")
    private Integer orderDishIngredientId;

    // 注文料理ID
    @ManyToOne
    @JoinColumn(name = "order_dish_id")
    private OrderDish orderDish;

    // 食材ID
    @ManyToOne
    @JoinColumn(name = "ingredient_id")
    private Ingredient ingredient;

    // 食材名
    @Column(name = "ingredient_name")
    private String ingredientName;

    // 数量
    private Integer quantity;

    // 単価
    @Column(name = "unit_price")
    private Integer unitPrice;

    // グラム数（1選択あたり）
    @Column(name = "weight_grams")
    private Integer weightGrams;

    // 作成日時
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 更新日時
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}