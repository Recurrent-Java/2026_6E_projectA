
package com.recurrent.projectA.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.dto.AllergyCheckResultDto;
import com.recurrent.projectA.dto.CartAddFormDto;
import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.dto.OrderDishDto;
import com.recurrent.projectA.dto.OrderDishIngredientDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.entity.Cart;
import com.recurrent.projectA.entity.CartDish;
import com.recurrent.projectA.entity.CartDishIngredient;
import com.recurrent.projectA.repository.CartDishIngredientRepository;
import com.recurrent.projectA.repository.CartDishRepository;
import com.recurrent.projectA.repository.CartRepository;
import com.recurrent.projectA.repository.IngredientAllergenRepository;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.IngredientUnitSettingRepository;
import com.recurrent.projectA.repository.SoupAllergenRepository;
import com.recurrent.projectA.repository.SoupRepository;
import com.recurrent.projectA.repository.UserAllergenRepository;
import com.recurrent.projectA.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final SoupRepository soupRepository;
    private final IngredientRepository ingredientRepository;
    private final IngredientUnitSettingRepository ingredientUnitSettingRepository;
    private final UserAllergenRepository userAllergenRepository;
    private final SoupAllergenRepository soupAllergenRepository;
    private final IngredientAllergenRepository ingredientAllergenRepository;

    // カート保存用Repository
    private final CartRepository cartRepository;
    private final CartDishRepository cartDishRepository;
    private final CartDishIngredientRepository cartDishIngredientRepository;
    private final UserRepository userRepository;


    // カート内容の作成
    public CartOrderDto createCartOrder(CartAddFormDto form) {

        CartOrderDto order = new CartOrderDto();

        var soup = soupRepository.findById(form.getSoupId())
                .orElseThrow(() ->
                        new IllegalArgumentException("スープが見つかりません"));

        order.setSoupId(soup.getSoupId());
        order.setSoupName(soup.getSoupName());

        order.setSpicyLevel(convertSpicyLevelName(form.getSpicyLevel()));

        int commonUnitPrice = ingredientUnitSettingRepository.findAll().stream()
                .findFirst()
                .map(setting -> setting.getUnitPrice())
                .orElse(200);

        List<CartIngredientDto> selectedIngredients = new ArrayList<>();

        int oneBowlPrice = 0;

        int oneBowlCalories =
                soup.getCalories() != null ? soup.getCalories() : 0;

        if (form.getIngredientQuantities() != null) {

            for (Map.Entry<Integer, Integer> entry :
                    form.getIngredientQuantities().entrySet()) {

                Integer ingredientId = entry.getKey();
                Integer qty = entry.getValue();

                if (qty != null && qty > 0) {

                    var ingredient = ingredientRepository.findById(ingredientId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException("具材が見つかりません"));

                    int itemCalories =
                            ingredient.getCalories() != null
                            ? ingredient.getCalories() : 0;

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
        order.setSubtotal(oneBowlPrice);

        order.setSpicyLevelValue(
                form.getSpicyLevel() != null ? form.getSpicyLevel() : 0);

        return order;
    }


    // DBからカートを取得
    @Transactional(readOnly = true)
    public List<CartOrderDto> getCart(Integer userId) {

        List<CartOrderDto> cartItems = new ArrayList<>();

        Cart cart = cartRepository.findByUser_UserId(userId)
                .orElse(null);

        // カートが存在しない場合
        if (cart == null) {
            return cartItems;
        }

        List<CartDish> dishes =
                cartDishRepository.findByCart_CartIdOrderByCartDishIdAsc(
                        cart.getCartId());

        for (CartDish dish : dishes) {

            CartOrderDto order = new CartOrderDto();

            var soup = dish.getSoup();

            order.setSoupId(soup.getSoupId());
            order.setSoupName(soup.getSoupName());

            order.setSpicyLevelValue(dish.getSpicyLevel());
            order.setSpicyLevel(
                    convertSpicyLevelName(dish.getSpicyLevel()));

            order.setQuantity(dish.getQuantity());
            order.setTotalPrice(dish.getTotalPrice());
            order.setSubtotal(dish.getSubtotal());

            int totalCalories =
                    soup.getCalories() != null ? soup.getCalories() : 0;

            List<CartIngredientDto> ingredients = new ArrayList<>();

            List<CartDishIngredient> dishIngredients =
                    cartDishIngredientRepository
                            .findByCartDish_CartDishId(dish.getCartDishId());

            for (CartDishIngredient dishIngredient : dishIngredients) {

                var ingredient = dishIngredient.getIngredient();

                CartIngredientDto dto = new CartIngredientDto();

                int calories = ingredient.getCalories() != null
                        ? ingredient.getCalories() : 0;

                dto.setIngredientId(ingredient.getIngredientId());
                dto.setIngredientName(ingredient.getIngredientName());
                dto.setUnitPrice(dishIngredient.getUnitPrice());
                dto.setQuantity(dishIngredient.getQuantity());
                dto.setCalories(calories);

                ingredients.add(dto);

                totalCalories += calories * dishIngredient.getQuantity();
            }

            order.setIngredients(ingredients);
            order.setTotalCalories(totalCalories);

            cartItems.add(order);
        }

        return cartItems;
    }


    // カートをDBに保存・上書き
    @Transactional
    public void saveCart(Integer userId, List<CartOrderDto> cartItems) {

        // 既存のカートを取得
        Cart cart = cartRepository.findByUser_UserId(userId)
                .orElse(null);

        // カートが存在しない場合は新規作成
        if (cart == null) {

            var user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("ユーザーが見つかりません"));

            cart = new Cart();
            cart.setUser(user);

            cart = cartRepository.save(cart);
        }

        // 既存のカート内容を削除
        deleteCartContents(cart.getCartId());

        // 新しいカート内容を保存
        for (CartOrderDto order : cartItems) {

            var soup = soupRepository.findById(order.getSoupId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("スープが見つかりません"));

            CartDish dish = new CartDish();

            dish.setCart(cart);
            dish.setSoup(soup);
            dish.setSpicyLevel(order.getSpicyLevelValue());
            dish.setTotalPrice(order.getTotalPrice());
            dish.setQuantity(order.getQuantity());
            dish.setSubtotal(order.getSubtotal());

            dish = cartDishRepository.save(dish);

            // 料理に紐づく具材を保存
            for (CartIngredientDto item : order.getIngredients()) {

                var ingredient = ingredientRepository
                        .findById(item.getIngredientId())
                        .orElseThrow(() ->
                                new IllegalArgumentException("具材が見つかりません"));

                CartDishIngredient dishIngredient =
                        new CartDishIngredient();

                dishIngredient.setCartDish(dish);
                dishIngredient.setIngredient(ingredient);
                dishIngredient.setQuantity(item.getQuantity());
                dishIngredient.setUnitPrice(item.getUnitPrice());

                cartDishIngredientRepository.save(dishIngredient);
            }
        }
    }


    // カートを空にする
    @Transactional
    public void clearCart(Integer userId) {

        Cart cart = cartRepository.findByUser_UserId(userId)
                .orElse(null);

        if (cart != null) {
            deleteCartContents(cart.getCartId());
        }
    }


    // カート内の料理・具材を削除
    private void deleteCartContents(Integer cartId) {

        List<CartDish> dishes =
                cartDishRepository.findByCart_CartIdOrderByCartDishIdAsc(cartId);

        // 先に具材を削除
        for (CartDish dish : dishes) {

            cartDishIngredientRepository
                    .deleteByCartDish_CartDishId(dish.getCartDishId());
        }

        cartDishIngredientRepository.flush();

        // 次に料理を削除
        cartDishRepository.deleteByCart_CartId(cartId);

        cartDishRepository.flush();
    }


    // 辛さの表示名変換
    private String convertSpicyLevelName(Integer level) {

        if (level == null) {
            return "なし";
        }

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


    // アレルギーチェック
    public AllergyCheckResultDto checkAllergies(
            Integer userId, List<CartOrderDto> cartItems) {

        AllergyCheckResultDto result = new AllergyCheckResultDto();

        List<Integer> userAllergenIds =
                userAllergenRepository.findAllergenIdsByUserId(userId);

        if (userAllergenIds == null || userAllergenIds.isEmpty()) {

            result.setStatus("UNREGISTERED");

            return result;
        }

        Set<Integer> userAllergenSet = new HashSet<>(userAllergenIds);

        List<AllergyCheckResultDto.MatchedDishDto> matchedDishes =
                new ArrayList<>();

        for (CartOrderDto order : cartItems) {

            List<String> matchedItemNames = new ArrayList<>();

            List<Integer> soupAllergens =
                    soupAllergenRepository
                            .findAllergenIdsBySoupId(order.getSoupId());

            boolean soupMatched =
                    soupAllergens.stream().anyMatch(userAllergenSet::contains);

            if (soupMatched) {
                matchedItemNames.add(order.getSoupName() + "（スープ）");
            }

            for (CartIngredientDto ing : order.getIngredients()) {

                List<Integer> ingAllergens =
                        ingredientAllergenRepository
                                .findAllergenIdsByIngredientId(
                                        ing.getIngredientId());

                boolean ingMatched =
                        ingAllergens.stream().anyMatch(userAllergenSet::contains);

                if (ingMatched) {
                    matchedItemNames.add(ing.getIngredientName());
                }
            }

            if (!matchedItemNames.isEmpty()) {

                AllergyCheckResultDto.MatchedDishDto dishDto =
                        new AllergyCheckResultDto.MatchedDishDto();

                dishDto.setDishTitle(
                        order.getSoupName() + "（" + order.getSpicyLevel() + "）");

                dishDto.setMatchedItems(matchedItemNames);

                matchedDishes.add(dishDto);
            }
        }

        if (!matchedDishes.isEmpty()) {

            result.setStatus("MATCHED");
            result.setMatchedDishes(matchedDishes);

        } else {

            result.setStatus("NONE");
        }

        return result;
    }
 // 過去の注文内容でカートを上書きする
    @Transactional
    public List<CartOrderDto> reorder(Integer userId, OrderDto order) {

        // 本人の注文か確認
        if (order == null || !userId.equals(order.getUserId())) {
            throw new IllegalArgumentException("注文情報が見つかりません。");
        }

        List<CartOrderDto> cartItems = new ArrayList<>();

        // 注文料理ごとにカート情報を作成
        for (OrderDishDto dish : order.getOrderDishDtos()) {

            // スープの存在・削除確認
            var soup = soupRepository.findById(dish.getSoupId())
                    .orElseThrow(() ->
                        new IllegalArgumentException("スープが見つかりません。"));

            if (Boolean.TRUE.equals(soup.getIsDeleted())) {
                throw new IllegalArgumentException("販売終了したスープが含まれています。");
            }

            Map<Integer, Integer> ingredientQuantities = new HashMap<>();

            // 注文時の具材と数量を取得
            for (OrderDishIngredientDto ingredient : dish.getOrderDishIngredients()) {

                var currentIngredient = ingredientRepository
                        .findById(ingredient.getIngredientId())
                        .orElseThrow(() ->
                            new IllegalArgumentException("具材が見つかりません。"));

                if (Boolean.TRUE.equals(currentIngredient.getIsDeleted())) {
                    throw new IllegalArgumentException("販売終了した具材が含まれています。");
                }

                ingredientQuantities.put(
                        ingredient.getIngredientId(),
                        ingredient.getQuantity());
            }

            // カート追加用フォームを生成
            CartAddFormDto form = new CartAddFormDto();

            form.setSoupId(dish.getSoupId());
            form.setSpicyLevel(dish.getSpyceLevel());
            form.setIngredientQuantities(ingredientQuantities);

            // 現在の価格でカート情報を生成
            CartOrderDto cartItem = createCartOrder(form);

            // 過去の注文数量を反映
            cartItem.setQuantity(dish.getQuantity());
            cartItem.setSubtotal(
                    cartItem.getTotalPrice() * dish.getQuantity());

            cartItems.add(cartItem);
        }

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("注文内容がありません。");
        }

        // 既存のカートを上書き保存
        saveCart(userId, cartItems);

        return cartItems;
    }
}