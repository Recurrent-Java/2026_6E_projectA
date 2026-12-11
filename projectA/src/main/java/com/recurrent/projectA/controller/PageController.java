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
        
     // 特定商取引法に基づく表記
        @GetMapping("/legal")
        public String legal() {
            return "legal";
        }
}
