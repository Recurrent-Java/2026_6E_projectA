
package com.recurrent.projectA.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.dto.UserDto;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.AdministratorRepository;
import com.recurrent.projectA.repository.UserRepository;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final AdministratorRepository administratorRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UserRepository userRepository,
            AdministratorRepository administratorRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.administratorRepository = administratorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ログイン画面
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // 新規会員登録画面
    @GetMapping("/register")
    public String register(Model model) {

        // 入力フォーム用DTOを用意
        model.addAttribute("userDto", new UserDto());

        return "register";
    }

    // 新規会員登録処理
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("userDto") UserDto userDto,
            BindingResult bindingResult,
            @RequestParam(required = false) String agreement,
            Model model,
            HttpSession session) {

        // パスワード確認
        if (userDto.getPassword() != null
                && !userDto.getPassword().isBlank()
                && userDto.getPasswordConfirmation() != null
                && !userDto.getPasswordConfirmation().isBlank()
                && !userDto.getPassword().equals(
                        userDto.getPasswordConfirmation())) {

            bindingResult.rejectValue(
                    "passwordConfirmation",
                    "passwordMismatch",
                    "パスワードが一致していません。");
        }

        // 利用規約への同意確認
        if (agreement == null) {
            model.addAttribute(
                    "agreementError",
                    "利用規約に同意してください。");
        }

        // メールアドレスの重複確認
        if (userDto.getEmail() != null
                && !userDto.getEmail().isBlank()
                && userRepository.existsByEmail(userDto.getEmail())) {

            bindingResult.rejectValue(
                    "email",
                    "emailDuplicate",
                    "このメールアドレスは既に登録されています。");

        } else if (userDto.getEmail() != null
                && !userDto.getEmail().isBlank()
                && administratorRepository.findByEmail(
                        userDto.getEmail()).isPresent()) {

            bindingResult.rejectValue(
                    "email",
                    "emailDuplicate",
                    "このメールアドレスは既に登録されています。");
        }

        // 入力エラーがあれば登録画面に戻る
        if (bindingResult.hasErrors()
                || agreement == null) {

            return "register";
        }

        // 会員情報をEntityにセット
        User user = new User();

        user.setUserName(userDto.getUserName());
        user.setEmail(userDto.getEmail());
        user.setPassword(
                passwordEncoder.encode(userDto.getPassword()));
        user.setPhone(userDto.getPhone());
        user.setPostalCode(userDto.getPostalCode());
        user.setPrefecture(userDto.getPrefecture());
        user.setCity(userDto.getCity());
        user.setAddressLine(userDto.getAddressLine());

        // DBに保存
        User savedUser = userRepository.save(user);

        // 登録後のユーザーIDをDTOにセット
        userDto.setUserId(savedUser.getUserId());

        // パスワード情報はセッションに保存しない
        userDto.setPassword(null);
        userDto.setPasswordConfirmation(null);

        // ユーザーDTOをセッションに保存
        session.setAttribute(
                "registrationUserDto",
                userDto);

        // 登録完了後はアレルギー登録画面へ
        return "redirect:/allergyRegistration";
    }
}
