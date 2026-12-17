package com.recurrent.projectA.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

/**
 * 注文番号採番管理
 */
@Entity
@Table(name = "order_number_sequences")
@Getter
@Setter
public class OrderNumberSequence {

	// 採番日
	@Id
	@Column(name = "sequence_date")
	private LocalDate sequenceDate;

	// 最終採番番号
	@Column(name = "last_sequence_number")
	private Integer lastSequenceNumber;

	// 作成日時
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時
	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}