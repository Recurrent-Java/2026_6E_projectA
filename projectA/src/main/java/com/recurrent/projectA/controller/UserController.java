package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class UserController {

    // マイページ
    @GetMapping("/myPage")
    public String myPage() {
        return "myPage";
    }
    
    // 会員情報修正
    @GetMapping("/editInformation")
    public String editInformation() {
        return "editInformation";
    }
    

    
    // パスワード変更画面
    @GetMapping("/changePassword")
    public String changePassword() {
        return "changePassword";
    }
    
}
