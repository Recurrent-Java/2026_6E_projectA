package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.recurrent.projectA.dto.AdminRegisterDto;
import com.recurrent.projectA.dto.OrderStatusDto;
import com.recurrent.projectA.dto.ProductFormDto;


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
 // 商品追加データの受け取り
    @PostMapping("/productAdd")
    public String productAdd(
            @ModelAttribute ProductFormDto productFormDto,
            BindingResult bindingResult,
            Model model) {

        // データ型のチェック
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "入力内容を確認してください");
            return "admin/productAdd";
        }

        // カテゴリのチェック
        if (productFormDto.getCategory() == null
                || productFormDto.getCategory() < 1
                || productFormDto.getCategory() > 3) {

            model.addAttribute("error", "カテゴリを正しく選択してください");
            return "admin/productAdd";
        }

        // 商品名のチェック
        if (productFormDto.getName() == null
                || productFormDto.getName().isBlank()) {

            model.addAttribute("error", "商品名を入力してください");
            return "admin/productAdd";
        }

        // 単価のチェック
        if (productFormDto.getPrice() == null
                || productFormDto.getPrice() < 0) {

            model.addAttribute("error", "単価を正しく入力してください");
            return "admin/productAdd";
        }

        // 在庫数のチェック
        if (productFormDto.getStock() == null
                || productFormDto.getStock() < 0) {

            model.addAttribute("error", "在庫数を正しく入力してください");
            return "admin/productAdd";
        }

        // DB連携前の動作確認
        model.addAttribute("message",
                "入力チェックが完了しました（未保存）");

        return "admin/productAdd";
    }

    // 商品編集
    @GetMapping("/productEdit")
    public String productEdit() {
        return "admin/productEdit";
    }
 // 商品編集データの受け取り
    @PostMapping("/productEdit")
    public String productEdit(
            @ModelAttribute ProductFormDto productFormDto,
            Model model) {

        model.addAttribute("message", "商品情報を受け取りました");

        return "admin/productEdit";
    }
    // 管理者登録
    @GetMapping("/register")
    public String register() {
        return "admin/adminRegister";
    }
 // 管理者登録データの受け取り
    @PostMapping("/register")
    public String register(
            @ModelAttribute AdminRegisterDto adminRegisterDto,
            Model model) {

        model.addAttribute("message", "管理者情報を受け取りました");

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
 // 配送ステータスの受け取り
    @PostMapping("/orderDetail")
    public String orderDetail(
            @ModelAttribute OrderStatusDto orderStatusDto,
            Model model) {

        model.addAttribute("message", "配送情報を受け取りました");

        return "admin/orderDetail";
    }
}