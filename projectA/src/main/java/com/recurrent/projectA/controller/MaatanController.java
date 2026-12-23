package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MaatanController {

    @GetMapping("/maatan")
    public String maatan() {
        return "maatan";
    }
}