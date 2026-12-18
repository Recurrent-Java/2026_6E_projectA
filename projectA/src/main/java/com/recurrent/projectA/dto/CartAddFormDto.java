package com.recurrent.projectA.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

@Data
public class CartAddFormDto {
    private Integer soupId;
    private Integer spicyLevel;
    // キー：具材ID、値：数量（0個以上の全具材が入ってくる）
    private Map<Integer, Integer> ingredientQuantities = new HashMap<>();
}
