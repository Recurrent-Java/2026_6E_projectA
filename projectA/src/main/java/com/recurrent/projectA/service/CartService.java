package com.recurrent.projectA.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.recurrent.projectA.dto.CartAddFormDto;
import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.IngredientUnitSettingRepository;
import com.recurrent.projectA.repository.SoupRepository;

// ※お使いのEntityとRepositoryをimportしてください
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final SoupRepository soupRepository;
    private final IngredientRepository ingredientRepository;
    // ★単価設定を取得するRepositoryを追加（クラス名はお使いのものに合わせてください）
    private final IngredientUnitSettingRepository ingredientUnitSettingRepository;

    public CartOrderDto createCartOrder(CartAddFormDto form) {
        CartOrderDto order = new CartOrderDto();

        // 1. スープ情報の取得
        var soup = soupRepository.findById(form.getSoupId())
                .orElseThrow(() -> new IllegalArgumentException("スープが見つかりません"));
        order.setSoupId(soup.getSoupId());
        order.setSoupName(soup.getSoupName());

        // 2. 辛さの表示名設定
        order.setSpicyLevel(convertSpicyLevelName(form.getSpicyLevel()));

        // ★ 具材1個あたりの共通単価を取得（例：200円）
        int commonUnitPrice = ingredientUnitSettingRepository.findAll().stream()
                .findFirst()
                .map(setting -> setting.getUnitPrice())
                .orElse(200);

        // 3. 具材のリスト化＆金額・カロリーの合計計算
        List<CartIngredientDto> selectedIngredients = new ArrayList<>();
        int oneBowlPrice = 0;    // スープに基本料金がある場合は初期値に設定
        int oneBowlCalories = 0; // スープにカロリーがある場合は soup.getCalories() を初期値に設定

        if (form.getIngredientQuantities() != null) {
            for (Map.Entry<Integer, Integer> entry : form.getIngredientQuantities().entrySet()) {
                Integer ingredientId = entry.getKey();
                Integer qty = entry.getValue();

                if (qty != null && qty > 0) {
                    var ingredient = ingredientRepository.findById(ingredientId)
                            .orElseThrow(() -> new IllegalArgumentException("具材が見つかりません"));

                    // null対策をしてカロリーを取得
                    int itemCalories = (ingredient.getCalories() != null) ? ingredient.getCalories() : 0;

                    CartIngredientDto itemDto = new CartIngredientDto();
                    itemDto.setIngredientId(ingredient.getIngredientId());
                    itemDto.setIngredientName(ingredient.getIngredientName());
                    itemDto.setUnitPrice(commonUnitPrice);
                    itemDto.setCalories(itemCalories);
                    itemDto.setQuantity(qty);

                    selectedIngredients.add(itemDto);
                    oneBowlPrice += commonUnitPrice * qty;
                    oneBowlCalories += itemCalories * qty; // ★カロリー加算
                }
            }
        }

        order.setIngredients(selectedIngredients);
        order.setQuantity(1);
        order.setTotalPrice(oneBowlPrice);
        order.setTotalCalories(oneBowlCalories); // ★1杯あたりの合計カロリーをセット
        order.setSubtotal(oneBowlPrice * 1);

        return order;
    }

    private String convertSpicyLevelName(Integer level) {
        if (level == null) return "なし";
        return switch (level) {
            case 0 -> "なし";
            case 1 -> "ちょい辛";
            case 2 -> "小辛";
            case 3 -> "中辛";
            case 4 -> "大辛";
            case 5 -> "激辛";
            default -> "なし";
        };
    }
}
