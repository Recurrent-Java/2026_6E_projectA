package com.recurrent.projectA.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

// 支払いステータスマスタ

@Entity
@Table(name = "payment_method_master")
@Getter
@Setter
public class PaymentMethodMaster {

    @Id // 主キー
    @GeneratedValue(strategy = GenerationType.IDENTITY)// A_I
    @Column(name = "delivery_status_id")
    private Integer deliveryStatusId;  // 支払いステータスID
    
    @Column(name = "delivery_status_name")
    private String deliveryStatusName;  // 支払いステータス名
    
}
