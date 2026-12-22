package com.recurrent.projectA.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.IngredientCategoryMaster;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.service.ProductListService;

import lombok.RequiredArgsConstructor;

/**
 * 商品一覧Controller
 */
@Controller
@RequiredArgsConstructor
public class ProductListController {

	private final ProductListService productListService;

	/**
	 * 商品一覧画面
	 */
	@GetMapping("/products")
	public String productList(
			@RequestParam(required = false) String set,
			Model model) {

		// Step 1：スープ一覧
		List<Soup> soupList = productListService.getSoupList();

		model.addAttribute("soupList", soupList);

		// スープごとのアレルゲン名
		Map<Integer, String> soupAllergenNames = productListService.getSoupAllergenNames(soupList);

		model.addAttribute(
				"soupAllergenNames", soupAllergenNames);

		// Step 3：カテゴリ一覧
		List<IngredientCategoryMaster> categoryList = productListService.getCategoryList();

		model.addAttribute("categoryList", categoryList);

		// カテゴリごとの食材一覧
		Map<Integer, List<Ingredient>> ingredientsByCategory = productListService.getIngredientsByCategory(
				categoryList);

		model.addAttribute(
				"ingredientsByCategory", ingredientsByCategory);

		// 食材基本単位設定
		model.addAttribute(
				"ingredientUnitSetting",
				productListService.getIngredientUnitSetting());

		// 全食材一覧
		List<Ingredient> ingredientList = productListService.getIngredientList();

		// 食材ごとのアレルゲン名
		Map<Integer, String> ingredientAllergenNames = productListService.getIngredientAllergenNames(
				ingredientList);

		model.addAttribute(
				"ingredientAllergenNames",
				ingredientAllergenNames);

		// セット商品の初期選択具材
		if (!model.containsAttribute("presetQuantities")
				&& !model.containsAttribute("presetIngredientIds")) {

			List<Integer> presetIngredientIds = productListService.getPresetIngredientIds(set);

			model.addAttribute(
					"presetIngredientIds", presetIngredientIds);
		}

		// セット商品の初期選択スープ
		// カート編集・エラー発生時の選択内容を優先する
		if (!model.containsAttribute("presetSoupId")) {

			Integer presetSoupId = productListService.getPresetSoupId(set);

			model.addAttribute("presetSoupId", presetSoupId);
		}

		return "productList";
	}
}