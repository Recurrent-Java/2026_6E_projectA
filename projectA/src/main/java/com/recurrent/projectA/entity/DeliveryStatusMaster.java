package com.recurrent.projectA.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

//配送ステータスマスタ

@Entity
@Table(name = "delivery_status_master")
@Getter
@Setter
public class DeliveryStatusMaster {

    @Id // 主キー
    @GeneratedValue(strategy = GenerationType.IDENTITY)// A_I
    @Column(name = "delivery_status_id")
    private Integer deliveryStatusId;  // 配送ステータスID
    
    @Column(name = "delivery_status_name")
    private String deliveryStatusName;  // 配送ステータス名
}
