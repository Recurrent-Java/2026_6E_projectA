package com.recurrent.projectA.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.AllergyCheckResultDto;
import com.recurrent.projectA.dto.CartAddFormDto;
import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.CartService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    private static final String SESSION_CART_KEY = "cartItems";


    // カート画面の表示
    @GetMapping
    public String showCart(
            HttpSession session,
            Model model,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<CartOrderDto> cartItems =
                getCartItems(session, userDetails);

        int totalPrice = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        // アレルギーチェック
        if (!cartItems.isEmpty() && userDetails != null) {

            AllergyCheckResultDto allergyCheck =
                    cartService.checkAllergies(
                            userDetails.getUserId(), cartItems);

            model.addAttribute("allergyCheck", allergyCheck);
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);

        return "cart";
    }


    // カートへの商品追加・編集
    @PostMapping("/add")
    public String addToCart(
            @ModelAttribute CartAddFormDto form,
            @RequestParam(value = "editIndex", required = false)
                    Integer editIndex,
            HttpSession session,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {

        boolean hasIngredient =
                form.getIngredientQuantities() != null
                && form.getIngredientQuantities().values().stream()
                        .anyMatch(q -> q != null && q > 0);

        if (!hasIngredient) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "※具材は最低でも１個選択してください");

            return "redirect:/products";
        }

        CartOrderDto newOrder = cartService.createCartOrder(form);

        List<CartOrderDto> cartItems =
                getCartItems(session, userDetails);

        // 編集の場合
        if (editIndex != null
                && editIndex >= 0
                && editIndex < cartItems.size()) {

            int oldQty = cartItems.get(editIndex).getQuantity();

            newOrder.setQuantity(oldQty);
            newOrder.setSubtotal(newOrder.getTotalPrice() * oldQty);

            cartItems.set(editIndex, newOrder);

        } else {

            // 新規追加の場合
            cartItems.add(newOrder);
        }

        // カート内容を保存
        saveCartItems(session, userDetails, cartItems);

        return "redirect:/cart";
    }


    // 注文杯数の変更
    @PostMapping("/updateQuantity")
    public String updateQuantity(
            @RequestParam("index") int index,
            @RequestParam("delta") int delta,
            HttpSession session,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<CartOrderDto> cartItems =
                getCartItems(session, userDetails);

        if (index < 0 || index >= cartItems.size()) {
            return "redirect:/cart";
        }

        CartOrderDto order = cartItems.get(index);

        int currentQuantity =
                order.getQuantity() != null
                ? order.getQuantity() : 1;

        int newQuantity = Math.max(1, currentQuantity + delta);

        order.setQuantity(newQuantity);

        int unitPrice =
                order.getTotalPrice() != null
                ? order.getTotalPrice() : 0;

        order.setSubtotal(unitPrice * newQuantity);

        // 変更したカート内容を保存
        saveCartItems(session, userDetails, cartItems);

        return "redirect:/cart";
    }


    // カートを空にする
    @PostMapping("/clear")
    public String clearCart(
            HttpSession session,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // ログイン済みの場合はDBから削除
        if (userDetails != null) {

            cartService.clearCart(userDetails.getUserId());
        }

        // セッションからも削除
        session.removeAttribute(SESSION_CART_KEY);

        return "redirect:/cart";
    }
    
    // カート内の注文を1件削除
    @PostMapping("/remove")
    public String removeCartItem(
            @RequestParam("index") int index,
            HttpSession session,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<CartOrderDto> cartItems =
                getCartItems(session, userDetails);

        // 指定された番号が正しいか確認
        if (index < 0 || index >= cartItems.size()) {
            return "redirect:/cart";
        }

        // 指定された注文だけ削除
        cartItems.remove(index);

        // 削除後のカート内容を保存
        saveCartItems(session, userDetails, cartItems);

        return "redirect:/cart";
    }


    // カート内の商品を編集
    @GetMapping("/edit")
    public String editCartItem(
            @RequestParam("index") int index,
            HttpSession session,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {

        List<CartOrderDto> cartItems =
                getCartItems(session, userDetails);

        if (index < 0 || index >= cartItems.size()) {
            return "redirect:/cart";
        }

        CartOrderDto targetOrder = cartItems.get(index);

        Map<Integer, Integer> presetQuantities = new HashMap<>();

        for (CartIngredientDto ing : targetOrder.getIngredients()) {

            presetQuantities.put(
                    ing.getIngredientId(), ing.getQuantity());
        }

        redirectAttributes.addFlashAttribute("editIndex", index);

        redirectAttributes.addFlashAttribute(
                "presetSoupId", targetOrder.getSoupId());

        redirectAttributes.addFlashAttribute(
                "presetSpicyLevel", targetOrder.getSpicyLevelValue());

        redirectAttributes.addFlashAttribute(
                "presetQuantities", presetQuantities);

        return "redirect:/products";
    }


    // カート内容の取得
    private List<CartOrderDto> getCartItems(
            HttpSession session,
            UserDetailsImpl userDetails) {

        // ログイン済みの場合はDBから取得
        if (userDetails != null) {

            List<CartOrderDto> cartItems =
                    cartService.getCart(userDetails.getUserId());

            // 既存のセッション利用処理との互換性を維持
            session.setAttribute(SESSION_CART_KEY, cartItems);

            return cartItems;
        }

        // 未ログインの場合はセッションから取得
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems =
                (List<CartOrderDto>)
                        session.getAttribute(SESSION_CART_KEY);

        if (cartItems == null) {

            cartItems = new ArrayList<>();
        }

        return cartItems;
    }


    // カート内容の保存
    private void saveCartItems(
            HttpSession session,
            UserDetailsImpl userDetails,
            List<CartOrderDto> cartItems) {

        // ログイン済みの場合はDBに保存
        if (userDetails != null) {

            cartService.saveCart(
                    userDetails.getUserId(), cartItems);
        }

        // セッションにも保存
        session.setAttribute(SESSION_CART_KEY, cartItems);
    }
}