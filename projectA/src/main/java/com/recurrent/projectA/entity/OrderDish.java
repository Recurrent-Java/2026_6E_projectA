package com.recurrent.projectA.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * 注文料理
 */
@Entity
@Table(name = "order_dishes")
@Getter
@Setter
public class OrderDish {

	// 注文料理ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_dish_id")
	private Integer orderDishId;

	// 注文ID
	@ManyToOne
	@JoinColumn(name = "order_id")
	private Order order;

	// スープID
	@ManyToOne
	@JoinColumn(name = "soup_id")
	private Soup soup;

	// スープ名
	@Column(name = "soup_name")
	private String soupName;

	// スープカロリー
	@Column(name = "soup_calories")
	private Integer soupCalories;

	// 辛さレベル
	@Column(name = "spicy_level")
	private Integer spicyLevel;

	// 単価
	@Column(name = "total_price")
	private Integer totalPrice;

	// 料理1杯あたりカロリー
	@Column(name = "bowl_calories")
	private Integer bowlCalories;

	// 数量
	private Integer quantity;

	// 小計金額
	private Integer subtotal;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}