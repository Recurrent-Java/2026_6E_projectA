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
 * 配達ステータスマスタ
 */
@Entity
@Table(name = "delivery_status_master")
@Getter
@Setter
public class DeliveryStatusMaster {

	// 配達ステータスID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "delivery_status_id")
	private Integer deliveryStatusId;

	// 配達ステータス名
	@Column(name = "delivery_status_name")
	private String deliveryStatusName;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}