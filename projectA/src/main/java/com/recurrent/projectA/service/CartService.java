package com.recurrent.projectA.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.recurrent.projectA.dto.AllergyCheckResultDto;
import com.recurrent.projectA.dto.CartAddFormDto;
import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.repository.IngredientAllergenRepository;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.IngredientUnitSettingRepository;
import com.recurrent.projectA.repository.SoupAllergenRepository;
import com.recurrent.projectA.repository.SoupRepository;
import com.recurrent.projectA.repository.UserAllergenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final SoupRepository soupRepository;
    private final IngredientRepository ingredientRepository;
    private final IngredientUnitSettingRepository ingredientUnitSettingRepository;
    // ★不足していた3つのRepositoryを追加
    private final UserAllergenRepository userAllergenRepository;
    private final SoupAllergenRepository soupAllergenRepository;
    private final IngredientAllergenRepository ingredientAllergenRepository;

    public CartOrderDto createCartOrder(CartAddFormDto form) {
        CartOrderDto order = new CartOrderDto();

        // 1. スープ情報の取得
        var soup = soupRepository.findById(form.getSoupId())
                .orElseThrow(() -> new IllegalArgumentException("スープが見つかりません"));
        order.setSoupId(soup.getSoupId());
        order.setSoupName(soup.getSoupName());

        // 2. 辛さの表示名設定
        order.setSpicyLevel(convertSpicyLevelName(form.getSpicyLevel()));

        // 具材1個あたりの共通単価を取得（例：200円）
        int commonUnitPrice = ingredientUnitSettingRepository.findAll().stream()
                .findFirst()
                .map(setting -> setting.getUnitPrice())
                .orElse(200);

        // 3. 具材のリスト化＆金額・カロリーの合計計算
        List<CartIngredientDto> selectedIngredients = new ArrayList<>();
        int oneBowlPrice = 0;
        // スープ自体のカロリーも加算する場合は soup.getCalories() を初期値にする
        int oneBowlCalories = (soup.getCalories() != null) ? soup.getCalories() : 0;

        if (form.getIngredientQuantities() != null) {
            for (Map.Entry<Integer, Integer> entry : form.getIngredientQuantities().entrySet()) {
                Integer ingredientId = entry.getKey();
                Integer qty = entry.getValue();

                if (qty != null && qty > 0) {
                    var ingredient = ingredientRepository.findById(ingredientId)
                            .orElseThrow(() -> new IllegalArgumentException("具材が見つかりません"));

                    int itemCalories = (ingredient.getCalories() != null) ? ingredient.getCalories() : 0;

                    CartIngredientDto itemDto = new CartIngredientDto();
                    itemDto.setIngredientId(ingredient.getIngredientId());
                    itemDto.setIngredientName(ingredient.getIngredientName());
                    itemDto.setUnitPrice(commonUnitPrice);
                    itemDto.setCalories(itemCalories);
                    itemDto.setQuantity(qty);

                    selectedIngredients.add(itemDto);
                    oneBowlPrice += commonUnitPrice * qty;
                    oneBowlCalories += itemCalories * qty;
                }
            }
        }

        order.setIngredients(selectedIngredients);
        order.setQuantity(1);
        order.setTotalPrice(oneBowlPrice);
        order.setTotalCalories(oneBowlCalories);
        order.setSubtotal(oneBowlPrice * 1);

        order.setSpicyLevelValue(form.getSpicyLevel() != null ? form.getSpicyLevel() : 0);

        return order;
    }

    private String convertSpicyLevelName(Integer level) {
        if (level == null)
            return "なし";
        return switch (level) {
            case 0 -> "なし";
            case 1 -> "ちょい辛";
            case 2 -> "小辛";
            case 3 -> "中辛";
            case 4 -> "大辛";
            case 5 -> "激辛";
            default -> "なし";a
        };
    }

    public AllergyCheckResultDto checkAllergies(Integer userId, List<CartOrderDto> cartItems) {
        AllergyCheckResultDto result = new AllergyCheckResultDto();

        // 1. ユーザーのアレルギー登録を取得（小文字の変数名 userAllergenRepository ＆ 引数 userId に修正）
        List<Integer> userAllergenIds = userAllergenRepository.findAllergenIdsByUserId(userId);

        // パターンA：アレルギー情報が未登録（レコードが0件）の場合
        if (userAllergenIds == null || userAllergenIds.isEmpty()) {
            result.setStatus("UNREGISTERED");
            return result;
        }

        Set<Integer> userAllergenSet = new HashSet<>(userAllergenIds);
        List<AllergyCheckResultDto.MatchedDishDto> matchedDishes = new ArrayList<>();

        // 2. カート内の各料理（スープ＋具材）と照合
        for (CartOrderDto order : cartItems) {
            List<String> matchedItemNames = new ArrayList<>();

            // スープのアレルゲンチェック
            List<Integer> soupAllergens = soupAllergenRepository.findAllergenIdsBySoupId(order.getSoupId());
            boolean soupMatched = soupAllergens.stream().anyMatch(userAllergenSet::contains);
            if (soupMatched) {
                matchedItemNames.add(order.getSoupName() + "（スープ）");
            }

            // 各具材のアレルゲンチェック
            for (CartIngredientDto ing : order.getIngredients()) {
                List<Integer> ingAllergens = ingredientAllergenRepository
                        .findAllergenIdsByIngredientId(ing.getIngredientId());
                boolean ingMatched = ingAllergens.stream().anyMatch(userAllergenSet::contains);
                if (ingMatched) {
                    matchedItemNames.add(ing.getIngredientName());
                }
            }

            // 該当するものが1つでもあればリストに追加
            if (!matchedItemNames.isEmpty()) {
                AllergyCheckResultDto.MatchedDishDto dishDto = new AllergyCheckResultDto.MatchedDishDto();
                dishDto.setDishTitle(order.getSoupName() + "（" + order.getSpicyLevel() + "）");
                dishDto.setMatchedItems(matchedItemNames);
                matchedDishes.add(dishDto);
            }
        }

        // 3. 判定結果のセット
        if (!matchedDishes.isEmpty()) {
            result.setStatus("MATCHED");
            result.setMatchedDishes(matchedDishes);
        } else {
            result.setStatus("NONE");
        }

        return result;
    }
}
