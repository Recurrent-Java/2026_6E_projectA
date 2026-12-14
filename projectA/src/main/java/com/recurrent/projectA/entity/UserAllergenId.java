package com.recurrent.projectA.entity;

import java.io.Serializable;
import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class UserAllergenId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "allergen_id")
    private Integer allergenId;

    // 作成日時
    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    // 更新日時
    @Column(name = "updated_at", insertable = false, updatable = false)
    private Timestamp updatedAt;
}