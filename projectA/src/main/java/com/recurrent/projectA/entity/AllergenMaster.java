package com.recurrent.projectA.entity;

<<<<<<< HEAD
=======
import java.time.LocalDateTime;

>>>>>>> 4a29450 (進捗状況は六割がたです。認証、HTML等は終わっています。ENTITY,DB接続外まだ手付かずです)
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

<<<<<<< HEAD
//-- 01. アレルゲンマスタ

=======
>>>>>>> 4a29450 (進捗状況は六割がたです。認証、HTML等は終わっています。ENTITY,DB接続外まだ手付かずです)
@Entity
@Table(name = "allergen_master")
@Getter
@Setter
public class AllergenMaster {

<<<<<<< HEAD
    @Id // 主キー
    @GeneratedValue(strategy = GenerationType.IDENTITY)// A_I
    @Column(name = "allergen_id")
    private Integer allergenId;  // アレルゲンID
    
    @Column(name = "allergen_name")
    private String allergenName;  // アレルゲン名
    

}
=======
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "allergen_id")
    private Integer allergenId;

    @Column(name = "allergen_name")
    private String allergenName;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
>>>>>>> 4a29450 (進捗状況は六割がたです。認証、HTML等は終わっています。ENTITY,DB接続外まだ手付かずです)
