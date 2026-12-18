package com.recurrent.projectA.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.IngredientAllergen;
import com.recurrent.projectA.entity.IngredientCategoryMaster;
import com.recurrent.projectA.entity.IngredientUnitSetting;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.entity.SoupAllergen;
import com.recurrent.projectA.repository.IngredientAllergenRepository;
import com.recurrent.projectA.repository.IngredientCategoryMasterRepository;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.IngredientUnitSettingRepository;
import com.recurrent.projectA.repository.SoupAllergenRepository;
import com.recurrent.projectA.repository.SoupRepository;

import lombok.RequiredArgsConstructor;

/**
 * 商品一覧Service
 */
@Service
@RequiredArgsConstructor

public class ProductListService {
	private final SoupRepository soupRepository;
	private final IngredientRepository ingredientRepository;
	private final IngredientCategoryMasterRepository ingredientCategoryMasterRepository;
	private final IngredientAllergenRepository ingredientAllergenRepository;
	private final SoupAllergenRepository soupAllergenRepository;
	private final IngredientUnitSettingRepository ingredientUnitSettingRepository;
	
	/**
	 * スープ一覧を取得
	 */
	public List<Soup> getSoupList() {
	    return soupRepository.findAll();
	}

	/**
	 * スープごとのアレルゲン名を取得
	 */
	public Map<Integer, String> getSoupAllergenNames(List<Soup> soupList) {

	    return soupList.stream().collect(Collectors.toMap(
	        soup -> soup.getSoupId(),
	        soup -> {
	            List<SoupAllergen> soupAllergenList =
	                soupAllergenRepository.findBySoup_SoupId(soup.getSoupId());

	            return soupAllergenList.stream()
	                .map(sa -> sa.getAllergen().getAllergenName())
	                .distinct()
	                .collect(Collectors.joining("、"));
	        }
	    ));
	}
	/**
	 * 食材カテゴリ一覧を取得
	 */
	public List<IngredientCategoryMaster> getCategoryList() {
	    return ingredientCategoryMasterRepository.findAll();
	}

	/**
	 * カテゴリごとの食材一覧を取得
	 */
	public Map<Integer, List<Ingredient>> getIngredientsByCategory(
	        List<IngredientCategoryMaster> categoryList) {

	    return categoryList.stream().collect(Collectors.toMap(
	        IngredientCategoryMaster::getIngredientCategoryId,
	        category -> ingredientRepository
	            .findByIngredientCategory_IngredientCategoryId(
	                category.getIngredientCategoryId())
	    ));
	}
	/**
	 * 食材ごとのアレルゲン名を取得
	 */
	public Map<Integer, String> getIngredientAllergenNames(List<Ingredient> ingredientList) {

	    return ingredientList.stream().collect(Collectors.toMap(
	        ingredient -> ingredient.getIngredientId(),
	        ingredient -> {
	            List<IngredientAllergen> ingredientAllergenList =
	                ingredientAllergenRepository.findByIngredient_IngredientId(
	                    ingredient.getIngredientId());

	            return ingredientAllergenList.stream()
	                .map(ia -> ia.getAllergen().getAllergenName())
	                .distinct()
	                .collect(Collectors.joining("、"));
	        }
	    ));
	}
	/**
	 * セット商品の初期選択具材IDを取得
	 */
	public List<Integer> getPresetIngredientIds(String set) {

	    if ("standard".equals(set)) {
	        return List.of(8, 5, 7, 10, 32, 31, 101);
	    } else if ("shrimp".equals(set)) {
	        return List.of(104, 22, 101, 5, 8, 7, 11);
	    } else if ("vegetable".equals(set)) {
	        return List.of(5, 7, 8, 10, 11, 14, 15);
	    }

	    return List.of();
	}

	/**
	 * セット商品の初期選択スープIDを取得
	 */
	public Integer getPresetSoupId(String set) {
	    return "vegetable".equals(set) ? 3 : null;
	}
	
	/**
	 * 食材基本単位設定を取得
	 */
	public IngredientUnitSetting getIngredientUnitSetting() {
	    return ingredientUnitSettingRepository.findFirstByOrderBySettingIdAsc();
	}
	/**
	 * 全食材一覧を取得
	 */
	public List<Ingredient> getIngredientList() {
	    return ingredientRepository.findAll();
	}
}
