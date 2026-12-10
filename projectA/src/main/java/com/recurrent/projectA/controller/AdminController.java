package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController{   // 管理者ログイン
    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    // 管理者ホーム
    @GetMapping("/home")
    public String home() {
        return "admin/home";
    }

    // 会員一覧
    @GetMapping("/memberList")
    public String memberList() {
        return "admin/memberList";
    }

    // 会員詳細
    @GetMapping("/memberDetail")
    public String memberDetail() {
        return "admin/memberDetail";
    }

    // 会員削除完了
    @GetMapping("/memberDeleteComplete")
    public String memberDeleteComplete() {
        return "admin/memberDeleteComplete";
    }

    // 商品一覧
    @GetMapping("/productList")
    public String productList() {
        return "admin/productList";
    }

    // 商品追加
    @GetMapping("/productAdd")
    public String productAdd() {
        return "admin/productAdd";
    }

    // 商品編集
    @GetMapping("/productEdit")
    public String productEdit() {
        return "admin/productEdit";
    }

    // 管理者登録
    @GetMapping("/register")
    public String register() {
        return "admin/adminRegister";
    }

    // 管理者登録完了
    @GetMapping("/registerComplete")
    public String registerComplete() {
        return "admin/adminRegisterComplete";
    }

    // 注文一覧
    @GetMapping("/orderList")
    public String orderList() {
        return "admin/orderList";
    }

    // 注文詳細
    @GetMapping("/orderDetail")
    public String orderDetail() {
        return "admin/orderDetail";
    }
}