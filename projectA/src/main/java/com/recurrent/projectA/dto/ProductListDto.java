package com.recurrent.projectA.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * 管理者側の商品一覧および商品編集画面で
 * 使用する商品情報を管理するDTOクラス。
 */
@Getter
@Setter
public class ProductListDto {

    // 商品ID
    private Integer productId;

    // 商品種別（1：スープ、3：食材）
    private Integer category;

    // 食材カテゴリID（スープの場合はnull）
    private Integer ingredientCategoryId;

    // 商品名
    private String name;

    // 価格
    private Integer price;

    // 在庫数
    private Integer stock;

    // 商品画像ファイル名
    private String imageFileName;

    // アレルゲン一覧
    private List<String> allergy;

    // コメント
    private String comment;

    // カロリー
    private Integer calories;
}