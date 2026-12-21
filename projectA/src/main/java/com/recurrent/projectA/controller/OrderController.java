
package com.recurrent.projectA.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

        model.addAttribute(
                "orderHistoryList",
                orderService.findByUserId(userDetails.getUserId()));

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

        OrderDto order = orderService.findByOrderId(orderId);

        // 注文が存在しない、または本人の注文でない場合
        if (order == null
                || !order.getUserId().equals(userDetails.getUserId())) {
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
            HttpSession session,
            Model model) {

        // セッションからカート情報を取得
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems =
                (List<CartOrderDto>) session.getAttribute("cartItems");

        // カートが空の場合はカート画面へ戻す
        if (cartItems == null || cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        // 支払合計を計算
        int totalPrice = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        // 注文確認画面へデータを渡す
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);

        return "orderConfirm";
    }
}
