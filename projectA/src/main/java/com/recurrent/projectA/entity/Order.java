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
 * 注文
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {

    // 注文ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer orderId;

    // ユーザーID
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 注文日時
    @Column(name = "order_date_time")
    private LocalDateTime orderDateTime;

    // 合計金額
    @Column(name = "total_amount")
    private Integer totalAmount;

    // 支払方法ID
    @ManyToOne
    @JoinColumn(name = "payment_method_id")
    private PaymentMethodMaster paymentMethod;

    // 支払方法名
    @Column(name = "payment_method_name")
    private String paymentMethodName;

    // 注文ステータスID
    @ManyToOne
    @JoinColumn(name = "order_status_id")
    private OrderStatusMaster orderStatus;

    // 作成日時
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 更新日時
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}