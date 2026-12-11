package com.recurrent.projectA.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductFormDto {

    private Integer productId;

    private Integer category;

    private String name;

    private Integer price;

    private Integer stock;

    private MultipartFile image;

    private String comment;

    private List<String> allergy;

}