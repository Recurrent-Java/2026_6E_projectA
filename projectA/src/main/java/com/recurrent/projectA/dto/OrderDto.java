package com.recurrent.projectA.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDto {

	// 注文ID
    private Integer orderId;
    // ユーザーID
    private Integer userId;
    // ユーザー名
    private String userName;
	// 合計カロリー
	private Integer totalCalories;
    // 注文日時
    private LocalDateTime orderDate;
    // 支払方法
    private String paymentMethodName;
    // 合計金額
    private Integer totalAmount;
    // 注文状況ID
    private Integer orderStatusId;
    // 注文状況名
    private String orderStatusName;
    // 注文料理DTO
    private List<OrderDishDto> orderDishDtos;
    // 配達DTO
    private DeliveryDto deliveryDto;
}