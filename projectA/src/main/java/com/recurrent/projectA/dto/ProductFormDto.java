package com.recurrent.projectA.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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
	@NotBlank(message = "カテゴリを選択してください。")
	private String categorySelection;

	// 商品名
	@NotBlank(message = "商品名を入力してください。")
	@Size(max = 50, message = "商品名は50文字以内で入力してください。")
	private String name;

	// カロリー
	@NotNull(message = "カロリーを入力してください。")
	@Min(value = 0, message = "カロリーは0～1000の数値で入力してください。")
	@Max(value = 1000, message = "カロリーは0～1000の数値で入力してください。")
	private Integer calories;

	// 在庫数
	@NotNull(message = "在庫数を入力してください。")
	@Min(value = 0, message = "在庫数は0～1000の数値で入力してください。")
	@Max(value = 1000, message = "在庫数は0～1000の数値で入力してください。")
	private Integer stock;

	// 画像ファイル名
	@Size(max = 255, message = "画像ファイル名は255文字以内にしてください。")
	private String imageFileName;

	// アップロードする画像ファイル
	private MultipartFile imageFile;

	// 画像の設定解除フラグ
	private boolean removeImage;

	// 商品コメント
	@Size(max = 255, message = "商品コメントは255文字以内で入力してください。")
	private String comment;

	// アレルゲン一覧
	private List<String> allergy;

	// 食材カテゴリID
	private Integer ingredientCategoryId;

	// 論理削除フラグ
	private Boolean isDeleted = false;
}