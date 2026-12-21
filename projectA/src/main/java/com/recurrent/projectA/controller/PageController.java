package com.recurrent.projectA.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.entity.PaymentMethodMaster;
import com.recurrent.projectA.service.PaymentService;

@Controller
public class PageController {

    private final PaymentService paymentService;

    // コンストラクタインジェクション
    public PageController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // トップページ
    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    // ホーム画面
    @GetMapping("/home")
    public String home() {
        return "home";
    }

    // ご利用ガイド画面
    @GetMapping("/guide")
    public String guide() {
        return "guide";
    }

    // お問い合わせ
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    // アレルギーへの配慮ページ
    @GetMapping("/aboutAllergy")
    public String aboutAllergy() {
        return "aboutAllergy";
    }

    // 配送先住所画面
    @GetMapping("/shippingAddress")
    public String shippingAddress() {
        return "shippingAddress";
    }

    // 支払い方法の選択画面
    @GetMapping("/payment")
    public String payment(Model model) {

        // DBから支払い方法一覧を取得
        model.addAttribute("paymentMethods",
                paymentService.findAll());

        return "payment";
    }

    // 選択した支払い方法を一時保存
    @PostMapping("/payment")
    public String savePayment(
            @RequestParam("paymentMethodId") Integer paymentMethodId,
            HttpSession session) {

        // DBから支払い方法を取得
        PaymentMethodMaster paymentMethod =
                paymentService.findById(paymentMethodId);

        // 存在しない支払い方法の場合
        if (paymentMethod == null) {
            return "redirect:/payment";
        }

        // 支払い方法IDをセッションに保存
        session.setAttribute("paymentMethodId",
                paymentMethod.getPaymentMethodId());

        // 支払い方法名をセッションに保存
        session.setAttribute("paymentMethodName",
                paymentMethod.getPaymentMethodName());

        // 注文確認画面へ遷移
        return "redirect:/orderConfirm";
    }

    // 特定商取引法に基づく表記
    @GetMapping("/notation")
    public String notation() {
        return "notation";
    }

    // アレルギー変更画面
    @GetMapping("/changeAllergy")
    public String changeAllergy() {
        return "changeAllergy";
    }

    // 退会画面
    @GetMapping("/cancelMembership")
    public String cancelMembership() {
        return "cancelMembership";
    }

    // 注文確認画面
    @GetMapping("/orderConfirm")
    public String orderConfirm() {
        return "orderConfirm";
    }

    // アレルギー登録画面
    // @GetMapping("/allergyRegistration")
    // public String allergyRegistration() {
    //     return "allergyRegistration";
    // }
}