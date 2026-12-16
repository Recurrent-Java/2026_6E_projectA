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
 * 配達
 */
@Entity
@Table(name = "deliveries")
@Getter
@Setter
public class Delivery {

    // 配達ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Integer deliveryId;

    // 注文ID
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    // 配達ステータスID
    @ManyToOne
    @JoinColumn(name = "delivery_status_id")
    private DeliveryStatusMaster deliveryStatus;

    // 注文者名
    @Column(name = "order_user_name")
    private String orderUserName;

    // 郵便番号
    @Column(name = "postal_code")
    private String postalCode;

    // 都道府県
    private String prefecture;

    // 市町村
    private String city;

    // 番地・建物名・部屋番号
    @Column(name = "address_line")
    private String addressLine;

    // 電話番号
    private String phone;

    // 出発日時
    @Column(name = "departure_at")
    private LocalDateTime departureAt;

    // 配達完了日時
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // 作成日時
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 更新日時
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}