package com.recurrent.projectA.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

//注文ステータスマスタ

@Entity
@Table(name = "order_status_master")
@Getter
@Setter
public class OrderStatusMaster {

    @Id // 主キー
    @GeneratedValue(strategy = GenerationType.IDENTITY)// A_I
    @Column(name = "order_status_id")
    private Integer orderStatusId;  // 注文ステータスID
    
    @Column(name = "order_status_name")
    private String orderStatusName;  // 注文ステータス名
        
        
}
