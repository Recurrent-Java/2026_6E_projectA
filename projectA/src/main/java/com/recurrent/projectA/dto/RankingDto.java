
package com.recurrent.projectA.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * ランキング表示用DTO
 * スープ・具材の両方で使用
 */
@Getter
@Setter
public class RankingDto {

    // スープID
    private Integer soupId;

    // 具材ID
    private Integer ingredientId;

    // ランキング対象の名前
    private String soupName;

    // 具材名
    private String ingredientName;

    // 画像ファイル名
    private String imageFileName;

    // 累計注文数量
    private Long orderCount;
}
