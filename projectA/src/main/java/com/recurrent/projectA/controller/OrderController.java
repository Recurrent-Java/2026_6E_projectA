package com.recurrent.projectA.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.OrderService;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 注文履歴画面
     */
    @GetMapping("/orderHistory")
    public String orderHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "orderHistoryList",
                orderService.findByUserId(
                        userDetails.getUserId()));

        return "orderHistory";
    }

    /**
     * 注文詳細画面
     */
    @GetMapping("/orderDetail")
    public String orderDetail(
            @RequestParam("orderId") Integer orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        OrderDto order = orderService.findByOrderId(orderId);

        // 注文が存在しない、または本人の注文でない場合
        if (order == null
                || !order.getUserId().equals(
                        userDetails.getUserId())) {

            return "redirect:/orderHistory";
        }

        model.addAttribute("order", order);

        return "orderDetail";
    }

    /**
     * 注文確認画面
     */
    @GetMapping("/order/confirm")
    public String orderConfirm(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            HttpSession session) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // セッションからカート情報を取得
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems =
                (List<CartOrderDto>)
                        session.getAttribute("cartItems");

        // カートが空の場合
        if (cartItems == null || cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        // PageControllerの注文確認画面へ遷移
        return "redirect:/orderConfirm";
    }

    /**
     * 注文確定処理
     */
    @PostMapping("/order/confirm")
    public String confirmOrder(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // セッションからカート情報を取得
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems =
                (List<CartOrderDto>)
                        session.getAttribute("cartItems");

        // カートが空の場合
        if (cartItems == null || cartItems.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "カートに商品が入っていません。");

            return "redirect:/cart";
        }

        // 支払方法IDを取得
        Integer paymentMethodId =
                (Integer) session.getAttribute("paymentMethodId");

        // 支払方法が未選択の場合
        if (paymentMethodId == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "支払方法を選択してください。");

            return "redirect:/payment";
        }

        // 配送先情報を取得
        @SuppressWarnings("unchecked")
        Map<String, String> shippingAddress =
                (Map<String, String>)
                        session.getAttribute("shippingAddress");

        // 配送先を登録したユーザーIDを取得
        Integer shippingUserId =
                (Integer) session.getAttribute("shippingUserId");

        // 別ユーザーの配送先情報は使用しない
        if (!userDetails.getUserId().equals(shippingUserId)) {
            shippingAddress = null;
        }

        try {

            // 注文情報をDBに保存
            Integer orderId = orderService.createOrder(
                    userDetails.getUserId(),
                    cartItems,
                    paymentMethodId,
                    shippingAddress);

            // 注文成功後にカート情報を削除
            session.removeAttribute("cartItems");

            // 支払方法のセッション情報を削除
            session.removeAttribute("paymentMethodId");
            session.removeAttribute("paymentMethodName");

            // 配送先のセッション情報を削除
            session.removeAttribute("shippingAddress");
            session.removeAttribute("shippingUserId");

            // 注文IDを引き継ぐ
            redirectAttributes.addFlashAttribute(
                    "orderId", orderId);

            // 注文完了メッセージ
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "ご注文が完了しました。");

            // 注文完了画面ができるまでの仮の遷移先
            return "redirect:/orderHistory";

        } catch (IllegalArgumentException e) {

            // 入力内容などに問題がある場合
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/orderConfirm";
        }
    }
}