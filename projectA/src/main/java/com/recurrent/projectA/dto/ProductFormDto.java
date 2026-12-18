package com.recurrent.projectA.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductFormDto {

    private Integer productId;
    private Integer category;
    private String name;
    private Integer stock;
    private Integer calories;
    private String imageFileName;
    private String comment;
    private List<String> allergy;
    private Integer ingredientCategoryId;
}