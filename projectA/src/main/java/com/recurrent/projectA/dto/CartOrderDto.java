package com.recurrent.projectA.dto;

import java.util.List;

import lombok.Data;

@Data
public class CartOrderDto {
    private Integer soupId;
    private String soupName;
    private Integer spicyLevelValue; // 辛さの数値（0〜5）
    private String spicyLevel; // "ちょい辛" などの表示用文字列
    private Integer quantity; // 麻辣湯の杯数（初期値 1）
    private List<CartIngredientDto> ingredients;
    private Integer totalPrice; // 1杯あたりの金額
    private Integer totalCalories; // 1杯あたりのカロリー（kcal）
    private Integer subtotal; // 小計（totalPrice * quantity）
}
