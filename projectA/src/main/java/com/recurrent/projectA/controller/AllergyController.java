package com.recurrent.projectA.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.dto.UserDto;
import com.recurrent.projectA.service.UserAllergenService;

/**
 * ユーザーのアレルギー情報を管理するControllerクラス。
 */
@Controller
public class AllergyController {

    private final UserAllergenService userAllergenService;

    /**
     * コンストラクタ
     */
    public AllergyController(
            UserAllergenService userAllergenService) {

        this.userAllergenService = userAllergenService;
    }

    // アレルギー登録画面
    @GetMapping("/allergyRegistration")
    public String allergyRegistration(
            HttpSession session,
            Model model) {

        // セッションから登録済みユーザー情報を取得
        UserDto userDto = (UserDto) session
                .getAttribute("registrationUserDto");

        // ユーザー情報が存在しない場合
        if (userDto == null || userDto.getUserId() == null) {

            return "redirect:/register";
        }

        // ユーザー情報を画面に渡す
        model.addAttribute("userDto", userDto);

        // アレルゲンマスタを画面に渡す
        model.addAttribute(
                "allergenList",
                userAllergenService.findAllAllergens());

        return "allergyRegistration";
    }

    // アレルギー登録処理
    @PostMapping("/allergyRegistration")
    public String registerAllergens(
            @RequestParam String allergyStatus,
            @RequestParam(name = "allergies", required = false) List<Integer> allergenIds,
            HttpSession session,
            Model model) {

        // セッションから登録済みユーザー情報を取得
        UserDto userDto = (UserDto) session
                .getAttribute("registrationUserDto");

        // ユーザー情報が存在しない場合
        if (userDto == null || userDto.getUserId() == null) {

            return "redirect:/register";
        }

        try {

            // アレルギー情報を登録
            userAllergenService.registerAllergens(
                    userDto.getUserId(),
                    allergyStatus,
                    allergenIds);

        } catch (IllegalArgumentException e) {

            // エラーメッセージを画面に渡す
            model.addAttribute("error", e.getMessage());

            // ユーザー情報を画面に渡す
            model.addAttribute("userDto", userDto);

            // アレルゲンマスタを再取得
            model.addAttribute(
                    "allergenList",
                    userAllergenService.findAllAllergens());

            // 選択状態を画面に渡す
            model.addAttribute("allergyStatus", allergyStatus);
            model.addAttribute("selectedAllergenIds", allergenIds);

            return "allergyRegistration";
        }

        // 登録用セッション属性を削除
        session.removeAttribute("registrationUserDto");

        // ログイン画面へ遷移
        return "redirect:/login";
    }
}