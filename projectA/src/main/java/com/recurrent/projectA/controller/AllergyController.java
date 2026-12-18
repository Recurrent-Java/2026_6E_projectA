package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AllergyController {

    // アレルギー登録画面
    @GetMapping("/allergyRegistration")
    public String allergyRegistration() {
        return "allergyRegistration";
    }
}
