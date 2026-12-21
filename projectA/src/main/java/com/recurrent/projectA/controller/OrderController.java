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
import com.recurrent.projectA.service.CartService;
import com.recurrent.projectA.service.OrderService;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService,
                           CartService cartService) {

        this.orderService = orderService;
        this.cartService = cartService;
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

            // 注文完了画面へ注文IDを渡す
            redirectAttributes.addAttribute("orderId", orderId);

            return "redirect:/order/complete";

        } catch (IllegalArgumentException e) {

            // 入力内容などに問題がある場合
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/orderConfirm";
        }
    }

    /**
     * 注文完了画面
     */
    @GetMapping("/order/complete")
    public String orderComplete(
            @RequestParam("orderId") Integer orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // 注文情報を取得
        OrderDto order = orderService.findByOrderId(orderId);

        // 注文が存在しない、または本人の注文でない場合
        if (order == null
                || !order.getUserId().equals(
                        userDetails.getUserId())) {

            return "redirect:/orderHistory";
        }

        model.addAttribute("order", order);

        return "orderComplete";
    }

    /**
     * 再注文処理
     * 過去の注文内容で既存カートを上書きする
     */
    @PostMapping("/order/reorder")
    public String reorder(
            @RequestParam("orderId") Integer orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        try {

            // 過去の注文情報を取得
            OrderDto order =
                    orderService.findByOrderId(orderId);

            // 注文が存在しない、または本人の注文でない場合
            if (order == null
                    || !userDetails.getUserId().equals(
                            order.getUserId())) {

                return "redirect:/orderHistory";
            }

            // 過去の注文内容でカートを上書き保存
            List<CartOrderDto> cartItems =
                    cartService.reorder(
                            userDetails.getUserId(),
                            order);

            // セッションにも反映
            session.setAttribute("cartItems", cartItems);

            // 支払方法をリセット
            session.removeAttribute("paymentMethodId");
            session.removeAttribute("paymentMethodName");

            // 成功メッセージ
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "過去の注文内容をカートに反映しました。");

            // カート画面へ遷移
            return "redirect:/cart";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/orderDetail?orderId=" + orderId;
        }
    }
}