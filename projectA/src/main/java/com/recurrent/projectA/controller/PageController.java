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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.entity.PaymentMethodMaster;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.UserRepository;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.PaymentService;

@Controller
public class PageController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    // コンストラクタインジェクション
    public PageController(
            PaymentService paymentService,
            UserRepository userRepository) {

        this.paymentService = paymentService;
        this.userRepository = userRepository;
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

    // 配送先情報を取得する共通処理
    @SuppressWarnings("unchecked")
    private Map<String, String> getShippingAddress(
            HttpSession session,
            UserDetailsImpl userDetails) {

        // 変更済みの配送先情報を取得
        Map<String, String> shippingAddress =
                (Map<String, String>)
                session.getAttribute("shippingAddress");

        // 同じユーザーの変更済み配送先がある場合
        if (shippingAddress != null
                && userDetails.getUserId().equals(
                        session.getAttribute("shippingUserId"))) {

            return shippingAddress;
        }

        // DBからログイン中の会員情報を取得
        User user = userRepository
                .findById(userDetails.getUserId())
                .orElse(null);

        if (user == null) {
            return null;
        }

        // 会員情報を配送先情報として設定
        shippingAddress = new HashMap<>();

        shippingAddress.put("name", user.getUserName());
        shippingAddress.put("phone", user.getPhone());
        shippingAddress.put("postalCode", user.getPostalCode());
        shippingAddress.put("prefecture", user.getPrefecture());
        shippingAddress.put("city", user.getCity());
        shippingAddress.put("address", user.getAddressLine());

        return shippingAddress;
    }

    // 配送先住所画面
    @GetMapping("/shippingAddress")
    public String shippingAddress(
            HttpSession session,
            Model model,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // 配送先情報を取得
        Map<String, String> shippingAddress =
                getShippingAddress(session, userDetails);

        if (shippingAddress == null) {
            return "redirect:/login";
        }

        // 配送先画面へ情報を渡す
        model.addAttribute("shippingAddress", shippingAddress);

        return "shippingAddress";
    }

    // 配送先情報の変更・一時保存
    @PostMapping("/shippingAddress")
    public String saveShippingAddress(
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("postalCode") String postalCode,
            @RequestParam("prefecture") String prefecture,
            @RequestParam("city") String city,
            @RequestParam("address") String address,
            HttpSession session,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // 必須項目の空欄チェック
        if (name.isBlank()
                || phone.isBlank()
                || postalCode.isBlank()
                || prefecture.isBlank()
                || city.isBlank()
                || address.isBlank()) {

            return "redirect:/shippingAddress";
        }

        // 入力された配送先情報をまとめる
        Map<String, String> shippingAddress = new HashMap<>();

        shippingAddress.put("name", name.trim());
        shippingAddress.put("phone", phone.trim());
        shippingAddress.put("postalCode", postalCode.trim());
        shippingAddress.put("prefecture", prefecture.trim());
        shippingAddress.put("city", city.trim());
        shippingAddress.put("address", address.trim());

        // 配送先情報をセッションに保存
        session.setAttribute("shippingAddress", shippingAddress);

        // 配送先情報を保存したユーザーID
        session.setAttribute("shippingUserId",
                userDetails.getUserId());

        // 注文確認画面へ戻る
        return "redirect:/orderConfirm";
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
    public String orderConfirm(
            HttpSession session,
            Model model,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // セッションからカート情報を取得
        @SuppressWarnings("unchecked")
        List<CartOrderDto> cartItems =
                (List<CartOrderDto>) session.getAttribute("cartItems");

        // カート情報がない場合
        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }

        // カート全体の支払合計を計算
        int totalPrice = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        // 配送先情報を取得
        Map<String, String> shippingAddress =
                getShippingAddress(session, userDetails);

        if (shippingAddress == null) {
            return "redirect:/login";
        }

        // 注文確認画面にカート情報を渡す
        model.addAttribute("cartItems", cartItems);

        // 注文確認画面に合計金額を渡す
        model.addAttribute("totalPrice", totalPrice);

        // 注文確認画面に配送先情報を渡す
        model.addAttribute("shippingAddress", shippingAddress);

        return "orderConfirm";
    }

    // アレルギー登録画面
    // @GetMapping("/allergyRegistration")
    // public String allergyRegistration() {
    //     return "allergyRegistration";
    // }
}