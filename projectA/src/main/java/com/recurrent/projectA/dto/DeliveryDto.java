package com.recurrent.projectA.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DeliveryDto {
	// 配達ID
	private Integer deliveryId;
	// 注文ID
	private Integer orderId;
	// 配達ステータスID
	private Integer deliveryStatusId;
	// 配達ステータス名
	private String deliveryStatusName;
	// 注文者名
	private String orderUserName;
	// 郵便番号
	private String postalCode;
	// 都道府県
	private String prefecture;
	// 市町村
	private String city;
	// 番地・建物名・部屋番号
	private String addressLine;
	// 電話番号
	private String phone;
	// 出発日時
	private LocalDateTime departureAt;
	// 配達完了日時
	private LocalDateTime completedAt;
}
