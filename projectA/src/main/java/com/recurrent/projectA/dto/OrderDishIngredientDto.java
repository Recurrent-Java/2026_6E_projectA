package com.recurrent.projectA.dto;

import lombok.Data;

@Data
public class OrderDishIngredientDto {

	// 注文料理食材ID
	private Integer orderDishIngredientId;
	// 食材ID
	private Integer ingredientId;
	// 食材名
	private String ingredientName;
	// カロリー
	private Integer calories;
	// 数量
	private Integer quantity;
	// 単価
	private Integer unitPrice;
	// グラム数
	private Integer weightGrams;
}
