package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
  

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
        
     // 支払い方法の選択
        @GetMapping("/payment")
        public String payment() {
            return "payment";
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

        

     // カート画面
        @GetMapping("/cart")
        public String cart() {
            return "cart";
        }  

     // 注文履歴画面
        @GetMapping("/orderHistory")
        public String orderHistory() {
            return "orderHistory";
        }
        
     // 注文確認画面
        @GetMapping("/orderConfirm")
        public String orderConfirm() {
            return "orderConfirm";
        }
     // アレルギー登録画面
      //  @GetMapping("/allergyRegistration")
       // public String allergyRegistration() {
        //    return "allergyRegistration";
        //}
}