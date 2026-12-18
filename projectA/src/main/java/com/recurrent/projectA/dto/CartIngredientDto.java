package com.recurrent.projectA.dto;

import lombok.Data;

@Data
public class CartIngredientDto {
    private Integer ingredientId;
    private String ingredientName;
    private Integer unitPrice;  // 値段
    private Integer calories; // 1個（50g）あたりのカロリー
    private Integer quantity;  // 個数
}
