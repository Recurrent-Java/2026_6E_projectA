package com.recurrent.projectA.controller;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.CartAddFormDto;
import com.recurrent.projectA.dto.CartOrderDto;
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
    public String showCart(HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems = (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);

        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }

        // カート全体の支払合計を計算
        int totalPrice = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);

        return "cart"; // cart.html を表示
    }

    // 商品一覧から「カートに追加」を押したときの処理
    @PostMapping("/add")
    public String addToCart(@ModelAttribute CartAddFormDto form,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        // 具材が1つも選ばれていない場合の簡易チェック
        boolean hasIngredient = form.getIngredientQuantities() != null &&
                form.getIngredientQuantities().values().stream().anyMatch(q -> q != null && q > 0);

        if (!hasIngredient) {
            // 必要に応じてエラーメッセージをセットして商品一覧へ戻す
            redirectAttributes.addFlashAttribute("errorMessage", "※具材は最低でも１個選択してください");
            return "redirect:/products";
        }

        // 注文DTOを作成してセッションのリストに追加
        CartOrderDto newOrder = cartService.createCartOrder(form);

        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems = (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);
        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }
        cartItems.add(newOrder);

        session.setAttribute(SESSION_CART_KEY, cartItems);

        // 二重送信防止のためカート表示へリダイレクト
        return "redirect:/cart";
    }
}
