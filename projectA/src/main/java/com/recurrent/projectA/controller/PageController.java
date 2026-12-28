package com.recurrent.projectA.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.dto.ShippingAddressDto;
import com.recurrent.projectA.entity.PaymentMethodMaster;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.UserRepository;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.CartService;
import com.recurrent.projectA.service.PaymentService;
import com.recurrent.projectA.service.StockService;

@Controller
public class PageController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final StockService stockService;

    // コンストラクタインジェクション
    public PageController(
            PaymentService paymentService,
            UserRepository userRepository,
            CartService cartService,
            StockService stockService) {

        this.paymentService = paymentService;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.stockService = stockService;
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
        Map<String, String> shippingAddress = (Map<String, String>) session.getAttribute("shippingAddress");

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
        Map<String, String> shippingAddress = getShippingAddress(session, userDetails);

        if (shippingAddress == null) {
            return "redirect:/login";
        }

        // DTOを作成
        ShippingAddressDto shippingAddressDto = new ShippingAddressDto();

        // 配送先情報をDTOに設定
        shippingAddressDto.setName(shippingAddress.get("name"));
        shippingAddressDto.setPhone(shippingAddress.get("phone"));
        shippingAddressDto.setPostalCode(shippingAddress.get("postalCode"));
        shippingAddressDto.setPrefecture(shippingAddress.get("prefecture"));
        shippingAddressDto.setCity(shippingAddress.get("city"));
        shippingAddressDto.setAddress(shippingAddress.get("address"));

        // 配送先画面へDTOを渡す
        model.addAttribute("shippingAddressDto", shippingAddressDto);

        return "shippingAddress";
    }

    // 配送先情報の変更・一時保存
    @PostMapping("/shippingAddress")
    public String saveShippingAddress(
            @Valid @ModelAttribute("shippingAddressDto") ShippingAddressDto shippingAddressDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // バリデーションエラーがある場合
        if (bindingResult.hasErrors()) {

            // 配送先編集画面に戻る
            return "shippingAddress";
        }

        // 入力された配送先情報をまとめる
        Map<String, String> shippingAddress = new HashMap<>();

        shippingAddress.put("name", shippingAddressDto.getName().trim());
        shippingAddress.put("phone", shippingAddressDto.getPhone().trim());
        shippingAddress.put("postalCode", shippingAddressDto.getPostalCode().trim());
        shippingAddress.put("prefecture", shippingAddressDto.getPrefecture().trim());
        shippingAddress.put("city", shippingAddressDto.getCity().trim());
        shippingAddress.put("address", shippingAddressDto.getAddress().trim());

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
        PaymentMethodMaster paymentMethod = paymentService.findById(paymentMethodId);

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

    // 注文確認画面
    @GetMapping("/orderConfirm")
    public String orderConfirm(
            HttpSession session,
            Model model,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {

        // 未ログインの場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // DBから最新のカート情報を取得
        List<CartOrderDto> cartItems = cartService.getCart(userDetails.getUserId());

        // カートが空の場合
        if (cartItems == null || cartItems.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "カートに商品が入っていません。");

            return "redirect:/cart";
        }

        // 注文確定エラーからのリダイレクトでない場合のみ
        // 在庫チェックを実施する
        if (!Boolean.TRUE.equals(
                model.getAttribute("orderConfirmError"))) {

            try {

                // カート全体の在庫チェック
                stockService.checkStock(cartItems);

            } catch (IllegalArgumentException e) {

                // エラーモーダルのタイトル
                redirectAttributes.addFlashAttribute(
                        "errorTitle",
                        "注文内容をご確認ください");

                // エラーメッセージ
                redirectAttributes.addFlashAttribute(
                        "errorMessage", e.getMessage());

                // 操作案内
                redirectAttributes.addFlashAttribute(
                        "errorGuide",
                        "注文内容を変更して、再度お試しください。");

                // カート画面へ戻る
                return "redirect:/cart";
            }
        }

        // 最新のカート情報をセッションに保存
        session.setAttribute("cartItems", cartItems);

        // カート全体の支払合計を計算
        int totalPrice = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        // 配送先情報を取得
        Map<String, String> shippingAddress = getShippingAddress(session, userDetails);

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