
package com.recurrent.projectA.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
}
