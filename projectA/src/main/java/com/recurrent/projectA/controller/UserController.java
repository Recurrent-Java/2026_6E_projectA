package com.recurrent.projectA.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.recurrent.projectA.security.UserDetailsImpl;

@Controller
public class UserController {

	// マイページ
	@GetMapping("/myPage")
	public String myPage(
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {

		model.addAttribute("memberName", userDetails.getName());
		model.addAttribute("memberEmail", userDetails.getUsername());
		model.addAttribute("memberAddress", userDetails.getAddress());
		model.addAttribute("memberPhone", userDetails.getPhone());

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
