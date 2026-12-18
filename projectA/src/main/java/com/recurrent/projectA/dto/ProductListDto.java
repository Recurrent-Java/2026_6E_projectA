package com.recurrent.projectA.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductListDto {

    private Integer productId;
    private Integer category;
    private String name;
    private Integer price;
    private Integer stock;
    private String image;
    private List<String> allergy;
    private String comment;
    private Integer calories;
}