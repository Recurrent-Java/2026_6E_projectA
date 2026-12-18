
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
    // スープカロリー
    private Integer soupCalories;
    // 辛さレベル
    private Integer spyceLevel;
    // 単価
    private Integer totalPrice;
    // 1杯あたりカロリー
    private Integer bowlCalories;
    // 数量
    private Integer quantity;
    // 小計
    private Integer subtotal;
    // 注文料理食材Dto
    private List<OrderDishIngredientDto> orderDishIngredients;

    // 辛さレベルの表示名
    public String getSpicyLevelName() {
        if (spyceLevel == null) {
            return "未設定";
        }

        return switch (spyceLevel) {
            case 0 -> "なし";
            case 1 -> "ちょい辛";
            case 2 -> "小辛";
            case 3 -> "中辛";
            case 4 -> "大辛";
            case 5 -> "激辛";
            default -> "未設定";
        };
    }
}
