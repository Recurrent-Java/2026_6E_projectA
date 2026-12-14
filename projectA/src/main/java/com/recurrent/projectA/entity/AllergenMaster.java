package com.recurrent.projectA.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

//-- 01. アレルゲンマスタ

@Entity
@Table(name = "allergen_master")
@Getter
@Setter
public class AllergenMaster {

    @Id // 主キー
    @GeneratedValue(strategy = GenerationType.IDENTITY)// A_I
    @Column(name = "allergen_id")
    private Integer allergenId;  // アレルゲンID
    
    @Column(name = "allergen_name")
    private String allergenName;  // アレルゲン名
    

}
