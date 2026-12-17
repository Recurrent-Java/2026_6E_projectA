package com.recurrent.projectA.dto;

import java.util.List;

import lombok.Data;

@Data
public class OrderDishDto {

	// 注文料理ID
	private Integer orderDishId;
	// スープID
	private Integer soupId;
	// スープ名
	private String soupName;
	// 辛さレベル
	private Integer spyceLevel;
	// 単価
	private Integer totalPrice;
	// 数量
	private Integer quantity;
	// 小計
	private Integer subtotal;
	// 注文料理食材Dto
	private List<OrderDishIngredientDto> orderDishIngredients;
}
