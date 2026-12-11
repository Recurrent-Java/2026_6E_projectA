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
}
