package com.recurrent.projectA.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

/**
 * 商品追加・商品編集画面の入力情報を管理するDTOクラス。
 *
 * スープおよび食材の商品情報、カテゴリ、
 * 画像ファイル、アレルゲン情報を管理する。
 */
@Getter
@Setter
public class ProductFormDto {

    // 商品ID（スープIDまたは食材ID）
    private Integer productId;

    // 商品種別（1：スープ、3：食材）
    private Integer category;

    // カテゴリ選択値
    private String categorySelection;

    // 商品名
    private String name;

    // 在庫数
    private Integer stock;

    // カロリー
    private Integer calories;

    // 画像ファイル名
    private String imageFileName;

    // アップロードする画像ファイル
    private MultipartFile imageFile;

    // 画像の設定解除フラグ
    private boolean removeImage;

    // 商品コメント
    private String comment;

    // アレルゲン一覧
    private List<String> allergy;

    // 食材カテゴリID
    private Integer ingredientCategoryId;
}