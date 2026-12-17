package com.recurrent.projectA.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * 注文ステータスマスタ
 */
@Entity
@Table(name = "order_status_master")
@Getter
@Setter
public class OrderStatusMaster {

	// 注文ステータスID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_status_id")
	private Integer orderStatusId;

	// 注文ステータス名
	@Column(name = "order_status_name")
	private String orderStatusName;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}