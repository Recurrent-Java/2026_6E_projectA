
package com.recurrent.projectA.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.UserDto;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.UserService;

@Controller
public class UserController {

	private final UserService userService;

	// コンストラクタインジェクション
	public UserController(UserService userService) {
		this.userService = userService;
	}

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

	// 会員情報修正画面
	@GetMapping("/editInformation")
	public String editInformation(
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {

		// 現在の会員情報を画面に渡す
		model.addAttribute("memberName", userDetails.getName());
		model.addAttribute("memberEmail", userDetails.getUsername());
		model.addAttribute("memberPhone", userDetails.getPhone());
		model.addAttribute("memberPostalCode", userDetails.getPostalCode());
		model.addAttribute("memberPrefecture", userDetails.getPrefecture());
		model.addAttribute("memberCity", userDetails.getCity());
		model.addAttribute("memberAddressLine", userDetails.getAddressLine());

		return "editInformation";
	}

	// 会員情報修正・保存
	@PostMapping("/editInformation")
	public String updateInformation(
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			@ModelAttribute UserDto userDto,
			Model model,
			RedirectAttributes redirectAttributes) {

		try {
			// ログイン中のユーザーIDを使って会員情報を更新
			User updatedUser = userService.updateUser(
					userDto, userDetails.getUserId());

			// ログイン中の認証情報も更新
			userDetails.updateUser(updatedUser);

			redirectAttributes.addFlashAttribute(
					"successMessage", "会員情報を更新しました。");

			return "redirect:/myPage";

		} catch (IllegalArgumentException e) {

			// 入力内容を画面に残す
			model.addAttribute("memberName", userDto.getUserName());
			model.addAttribute("memberEmail", userDto.getEmail());
			model.addAttribute("memberPhone", userDto.getPhone());
			model.addAttribute("memberPostalCode", userDto.getPostalCode());
			model.addAttribute("memberPrefecture", userDto.getPrefecture());
			model.addAttribute("memberCity", userDto.getCity());
			model.addAttribute("memberAddressLine", userDto.getAddressLine());

			// エラーメッセージを表示
			model.addAttribute("errorMessage", e.getMessage());

			return "editInformation";
		}
	}

	// パスワード変更画面
	@GetMapping("/changePassword")
	public String changePassword() {
		return "changePassword";
	}
}
