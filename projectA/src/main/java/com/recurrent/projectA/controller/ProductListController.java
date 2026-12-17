
package com.recurrent.projectA.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.IngredientAllergen;
import com.recurrent.projectA.entity.IngredientCategoryMaster;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.entity.SoupAllergen;
import com.recurrent.projectA.repository.IngredientAllergenRepository;
import com.recurrent.projectA.repository.IngredientCategoryMasterRepository;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.SoupAllergenRepository;
import com.recurrent.projectA.repository.SoupRepository;

import lombok.RequiredArgsConstructor;

/**
 * 商品一覧Controller
 */
@Controller
@RequiredArgsConstructor
public class ProductListController {

    private final SoupRepository soupRepository;

    private final IngredientRepository ingredientRepository;

    private final IngredientCategoryMasterRepository ingredientCategoryMasterRepository;

    private final IngredientAllergenRepository ingredientAllergenRepository;

    private final SoupAllergenRepository soupAllergenRepository;

    /**
     * 商品一覧画面
     */
	@GetMapping("/products")
	public String productList(
	        @RequestParam(required = false) String set,
	        Model model) {

        // =========================
        // Step 1：スープ一覧
        // =========================
        List<Soup> soupList = soupRepository.findAll();

        model.addAttribute("soupList", soupList);

        // スープごとのアレルゲン名
        Map<Integer, String> soupAllergenNames = soupList.stream().collect(Collectors.toMap(
                soup -> soup.getSoupId(),
                soup -> {
                    List<SoupAllergen> soupAllergenList = soupAllergenRepository.findBySoup_SoupId(
                            soup.getSoupId());

                    return soupAllergenList.stream()
                            .map(sa -> sa.getAllergen().getAllergenName())
                            .distinct()
                            .collect(Collectors.joining("、"));
                }));

        model.addAttribute("soupAllergenNames", soupAllergenNames);
        // =========================
        // Step 3：カテゴリ一覧
        // =========================
        List<IngredientCategoryMaster> categoryList = ingredientCategoryMasterRepository.findAll();

        model.addAttribute("categoryList", categoryList);

        // カテゴリごとの食材一覧
        Map<Integer, List<Ingredient>> ingredientsByCategory = categoryList.stream().collect(Collectors.toMap(
                IngredientCategoryMaster::getIngredientCategoryId,
                category -> ingredientRepository
                        .findByIngredientCategory_IngredientCategoryId(
                                category.getIngredientCategoryId())));

        model.addAttribute(
                "ingredientsByCategory",
                ingredientsByCategory);

        // 全食材一覧
        List<Ingredient> ingredientList = ingredientRepository.findAll();

        // 食材ごとのアレルゲン名
        Map<Integer, String> ingredientAllergenNames = ingredientList.stream().collect(Collectors.toMap(
                ingredient -> ingredient.getIngredientId(),
                ingredient -> {
                    List<IngredientAllergen> ingredientAllergenList = ingredientAllergenRepository
                            .findByIngredient_IngredientId(
                                    ingredient.getIngredientId());

                    return ingredientAllergenList.stream()
                            .map(ia -> ia.getAllergen().getAllergenName())
                            .distinct()
                            .collect(Collectors.joining("、"));
                }));

        model.addAttribute(
                "ingredientAllergenNames",
                ingredientAllergenNames);
        
     // セット商品の初期選択具材
        List<Integer> presetIngredientIds = List.of();

        if ("standard".equals(set)) {
            // 定番セット
            presetIngredientIds = List.of(8, 5, 7, 10, 32, 31, 101);

        } else if ("shrimp".equals(set)) {
            // 海老セット
            presetIngredientIds = List.of(104, 22, 101, 5, 8, 7, 11);
        }

        model.addAttribute("presetIngredientIds", presetIngredientIds);

        return "productList";
    }
}
