package com.recurrent.projectA.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

// 02. 食材カテゴリマスタ

@Entity
@Table(name = "ingredient_category_master")
@Getter
@Setter
public class IngredientCategoryMaster {

    @Id // 主キー
    @GeneratedValue(strategy = GenerationType.IDENTITY) // A_I
    @Column(name = "ingredient_category_id")
    private Integer ingredientCategoryId; // 食品カテゴリID

    @Column(name = "ingredient_category_name")
    private String ingredientCategoryName; // 食品カテゴリ名

}
