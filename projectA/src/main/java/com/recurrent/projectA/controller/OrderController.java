package com.recurrent.projectA.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
}
