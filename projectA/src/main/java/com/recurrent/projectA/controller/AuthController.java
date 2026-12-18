package com.recurrent.projectA.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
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
    public String register() {
        return "register";
    }

 // 新規会員登録処理
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String phone,
            @RequestParam String postalCode,
            @RequestParam String prefecture,
            @RequestParam String city,
            @RequestParam String address,
            @RequestParam(required = false) String agreement,
            Model model,
            HttpSession session) {

        // 必須項目の確認
        if (name.isBlank() || email.isBlank()
                || password.isBlank() || phone.isBlank()
                || postalCode.isBlank() || prefecture.isBlank()
                || city.isBlank() || address.isBlank()) {

            model.addAttribute("error",
                    "必須項目を入力してください。");
            return "register";
        }

        // パスワード一致確認
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error",
                    "パスワードが一致していません。");
            return "register";
        }

        // 利用規約への同意確認
        if (agreement == null) {
            model.addAttribute("error",
                    "利用規約に同意してください。");
            return "register";
        }

        // メールアドレスの重複確認
        if (userRepository.existsByEmail(email)
                || administratorRepository.findByEmail(email).isPresent()) {

            model.addAttribute("error",
                    "このメールアドレスは既に登録されています。");
            return "register";
        }

        // 会員情報をセット
        User user = new User();

        user.setUserName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setPostalCode(postalCode);
        user.setPrefecture(prefecture);
        user.setCity(city);
        user.setAddressLine(address);

        // DBに保存
        User savedUser = userRepository.save(user);

        // 登録後のユーザーDTOを生成
        UserDto userDto = new UserDto();

        userDto.setUserId(savedUser.getUserId());
        userDto.setUserName(savedUser.getUserName());
        userDto.setEmail(savedUser.getEmail());
        userDto.setPhone(savedUser.getPhone());
        userDto.setPostalCode(savedUser.getPostalCode());
        userDto.setPrefecture(savedUser.getPrefecture());
        userDto.setCity(savedUser.getCity());
        userDto.setAddressLine(savedUser.getAddressLine());

        // ユーザーDTOをセッションに保存
        session.setAttribute("registrationUserDto", userDto);

        // 登録完了後はアレルギー登録画面へ
        return "redirect:/allergyRegistration";
    }
}