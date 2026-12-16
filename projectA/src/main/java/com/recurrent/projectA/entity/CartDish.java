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
 * カート料理
 */
@Entity
@Table(name = "cart_dishes")
@Getter
@Setter
public class CartDish {

	// カート料理ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "cart_dish_id")
	private Integer cartDishId;

	// カートID
	@ManyToOne
	@JoinColumn(name = "cart_id")
	private Cart cart;

	// スープID
	@ManyToOne
	@JoinColumn(name = "soup_id")
	private Soup soup;

	// 辛さレベル
	@Column(name = "spicy_level")
	private Integer spicyLevel;

	// 単価
	@Column(name = "total_price")
	private Integer totalPrice;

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