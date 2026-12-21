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
    public String showCart(HttpSession session,
            Model model,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems = (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);

        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }

        // カート全体の支払合計を計算
        int totalPrice = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        // ログイン中かつカートに商品がある場合、アレルギー照合を実行
        if (!cartItems.isEmpty() && userDetails != null) {
            AllergyCheckResultDto allergyCheck = cartService.checkAllergies(userDetails.getUserId(), cartItems);
            model.addAttribute("allergyCheck", allergyCheck);
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);

        return "cart"; // cart.html を表示
    }
    
    

    // 商品一覧から「カートに追加」を押したときの処理
    @PostMapping("/add")
    public String addToCart(@ModelAttribute CartAddFormDto form,
            @RequestParam(value = "editIndex", required = false) Integer editIndex,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        boolean hasIngredient = form.getIngredientQuantities() != null &&
                form.getIngredientQuantities().values().stream().anyMatch(q -> q != null && q > 0);

        if (!hasIngredient) {
            redirectAttributes.addFlashAttribute("errorMessage", "※具材は最低でも１個選択してください");
            return "redirect:/products";
        }

        CartOrderDto newOrder = cartService.createCartOrder(form);

        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems = (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);
        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }

        if (editIndex != null && editIndex >= 0 && editIndex < cartItems.size()) {
            // ★編集モードの場合：元の注文杯数を引き継いで上書きする
            int oldQty = cartItems.get(editIndex).getQuantity();
            newOrder.setQuantity(oldQty);
            newOrder.setSubtotal(newOrder.getTotalPrice() * oldQty);
            cartItems.set(editIndex, newOrder);
        } else {
            // 新規追加モードの場合
            cartItems.add(newOrder);
        }

        session.setAttribute(SESSION_CART_KEY, cartItems);
        return "redirect:/cart";
        
    }

/**
 * カート内商品の注文数量を変更する
 */
@PostMapping("/updateQuantity")
public String updateQuantity(
        @RequestParam("index") int index,
        @RequestParam("delta") int delta,
        HttpSession session) {

    // Sessionからカート情報を取得
    @SuppressWarnings("unchecked")
    List<CartOrderDto> cartItems =
            (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);

    // カートが存在しない場合
    if (cartItems == null) {
        return "redirect:/cart";
    }

    // 指定された注文番号が存在するか確認
    if (index < 0 || index >= cartItems.size()) {
        return "redirect:/cart";
    }

    // 対象の商品を取得
    CartOrderDto order = cartItems.get(index);

    // 現在の数量を取得
    int currentQuantity =
            order.getQuantity() != null ? order.getQuantity() : 1;

    // 数量を変更（最低1杯）
    int newQuantity = Math.max(1, currentQuantity + delta);

    // 数量を更新
    order.setQuantity(newQuantity);

    // 小計を再計算
    int unitPrice =
            order.getTotalPrice() != null ? order.getTotalPrice() : 0;

    order.setSubtotal(unitPrice * newQuantity);

    // 更新したカート情報をSessionに保存
    session.setAttribute(SESSION_CART_KEY, cartItems);

    return "redirect:/cart";
}


    // ★注文取消（カートを空にする）処理
    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute(SESSION_CART_KEY);
        return "redirect:/cart";
    }

    // カートから「内容を修正する」を押したときの処理
    @GetMapping("/edit")
    public String editCartItem(@RequestParam("index") int index,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems = (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);

        if (cartItems == null || index < 0 || index >= cartItems.size()) {
            return "redirect:/cart";
        }

        CartOrderDto targetOrder = cartItems.get(index);

        // 具材IDと数量のMapを作成
        Map<Integer, Integer> presetQuantities = new HashMap<>();
        for (CartIngredientDto ing : targetOrder.getIngredients()) {
            presetQuantities.put(ing.getIngredientId(), ing.getQuantity());
        }

        // 商品一覧画面へ復元用データを引き継ぐ
        redirectAttributes.addFlashAttribute("editIndex", index);
        redirectAttributes.addFlashAttribute("presetSoupId", targetOrder.getSoupId());
        redirectAttributes.addFlashAttribute("presetSpicyLevel", targetOrder.getSpicyLevelValue());
        redirectAttributes.addFlashAttribute("presetQuantities", presetQuantities);

        return "redirect:/products";
    }

}
