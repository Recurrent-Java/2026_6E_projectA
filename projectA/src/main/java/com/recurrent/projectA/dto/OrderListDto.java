package com.recurrent.projectA.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderListDto {

    private Integer orderId;
    private Integer memberId;
    private String name;
    private LocalDateTime orderDate;
    private Integer totalPrice;
    private Integer status;
}