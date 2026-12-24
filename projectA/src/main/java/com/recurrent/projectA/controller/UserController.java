
package com.recurrent.projectA.controller;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.EditInformationDto;
import com.recurrent.projectA.entity.AllergenMaster;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.AllergenMasterRepository;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.AllergyService;
import com.recurrent.projectA.service.UserService;

@Controller
public class UserController {

    private final UserService userService;
    private final AllergyService allergyService;
    private final AllergenMasterRepository allergenMasterRepository;

    // コンストラクタインジェクション
    public UserController(
            UserService userService,
            AllergyService allergyService,
            AllergenMasterRepository allergenMasterRepository) {

        this.userService = userService;
        this.allergyService = allergyService;
        this.allergenMasterRepository = allergenMasterRepository;
    }

    // ========================================
    // マイページ画面
    // ========================================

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

    // ========================================
    // 会員情報変更画面
    // ========================================

    // 会員情報修正画面
    @GetMapping("/editInformation")
    public String editInformation(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model) {

        // 現在の会員情報をDTOに設定
        EditInformationDto dto = new EditInformationDto();

        dto.setUserName(userDetails.getName());
        dto.setEmail(userDetails.getUsername());
        dto.setPhone(userDetails.getPhone());
        dto.setPostalCode(userDetails.getPostalCode());
        dto.setPrefecture(userDetails.getPrefecture());
        dto.setCity(userDetails.getCity());
        dto.setAddressLine(userDetails.getAddressLine());

        // フォームに渡す
        model.addAttribute("editInformationDto", dto);

        return "editInformation";
    }

    // 会員情報修正・保存
    @PostMapping("/editInformation")
    public String updateInformation(
            @AuthenticationPrincipal UserDetailsImpl userDetails,

            @Valid @ModelAttribute("editInformationDto") EditInformationDto dto,

            BindingResult bindingResult,

            Model model,
            RedirectAttributes redirectAttributes) {

        // DTOのバリデーションエラー確認
        if (bindingResult.hasErrors()) {

            // 入力エラーがあれば修正画面に戻る
            return "editInformation";
        }

        try {

            // ログイン中のユーザーIDを使って会員情報を更新
            User updatedUser = userService.updateUser(
                    dto, userDetails.getUserId());

            // ログイン中の認証情報も更新
            userDetails.updateUser(updatedUser);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "会員情報を更新しました。");

            return "redirect:/myPage";

        } catch (IllegalArgumentException e) {

            // メールアドレス重複などのエラー
            model.addAttribute("errorMessage", e.getMessage());

            return "editInformation";
        }
    }

    // ========================================
    // パスワード変更画面
    // ========================================

    // パスワード変更画面表示
    @GetMapping("/changePassword")
    public String changePassword() {

        // パスワード変更画面を表示
        return "changePassword";
    }

    // パスワード変更・保存
    @PostMapping("/changePassword")
    public String updatePassword(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
        	
        	// 新しいパスワードの文字数チェック
        	if (newPassword.length() < 8 || newPassword.length() > 72) {
        	    throw new IllegalArgumentException(
        	            "パスワードは8文字以上72文字以内で入力してください。");
        	}

            // 新しいパスワードと確認用パスワードの一致確認
            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException(
                        "新しいパスワードが一致していません。");
            }

            // パスワード変更処理
            userService.changePassword(
                    userDetails.getUserId(),
                    currentPassword,
                    newPassword);

            // 更新成功メッセージ
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "パスワードを変更しました。");

            return "redirect:/myPage";

        } catch (IllegalArgumentException e) {

            // エラーメッセージを画面に表示
            model.addAttribute("errorMessage", e.getMessage());

            return "changePassword";
        }
    }

    // ========================================
    // アレルギー変更画面
    // ========================================

    // アレルギー変更画面表示
    @GetMapping("/changeAllergy")
    public String changeAllergy(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model) {

        // ログイン中のユーザーIDを取得
        Integer userId = userDetails.getUserId();

        // アレルゲン一覧を取得（99：アレルギーなしを除外）
        List<AllergenMaster> allergenList = allergenMasterRepository
                .findByAllergenIdNotOrderByAllergenIdAsc(99);

        // 現在登録されているアレルゲンIDを取得
        List<Integer> allergenIds = allergyService.getAllergenIds(userId);

        // 初期状態は未回答
        String allergyStatus = "unanswered";

        // チェックボックスに反映するID一覧
        List<Integer> selectedAllergenIds = new ArrayList<>();

        if (allergenIds.contains(99)) {

            // 99が登録されていればアレルギーなし
            allergyStatus = "no";

        } else if (!allergenIds.isEmpty()) {

            // 99以外が登録されていればアレルギーあり
            allergyStatus = "yes";
            selectedAllergenIds.addAll(allergenIds);
        }

        // 画面にデータを渡す
        model.addAttribute("allergenList", allergenList);
        model.addAttribute("allergyStatus", allergyStatus);
        model.addAttribute("selectedAllergenIds", selectedAllergenIds);

        return "changeAllergy";
    }

    // アレルギー情報保存
    @PostMapping("/changeAllergy")
    public String updateAllergy(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(name = "allergyStatus") String allergyStatus,
            @RequestParam(name = "allergies", required = false) List<Integer> allergenIds,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            // ログイン中のユーザーIDを取得
            Integer userId = userDetails.getUserId();

            // アレルギー情報を保存
            allergyService.saveAllergies(
                    userId, allergyStatus, allergenIds);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "アレルギー情報を更新しました。");

            return "redirect:/myPage";

        } catch (IllegalArgumentException e) {

            // エラー時にアレルゲン一覧を再取得
            List<AllergenMaster> allergenList = allergenMasterRepository
                    .findByAllergenIdNotOrderByAllergenIdAsc(99);

            // 入力した内容を画面に残す
            List<Integer> selectedAllergenIds = allergenIds != null ? allergenIds : new ArrayList<>();

            model.addAttribute("allergenList", allergenList);
            model.addAttribute("allergyStatus", allergyStatus);
            model.addAttribute("selectedAllergenIds", selectedAllergenIds);

            // エラーメッセージ
            model.addAttribute("errorMessage", e.getMessage());

            return "changeAllergy";
        }
    }

    // ========================================
    // 会員退会画面
    // ========================================

    // 会員退会画面表示
    @GetMapping("/cancelMembership")
    public String cancelMembership(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        // ログインしていない場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // 会員退会画面を表示
        return "cancelMembership";
    }

    // 会員退会処理
    @PostMapping("/cancelMembership")
    public String withdrawMembership(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(name = "agreement", defaultValue = "false") boolean agreement,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {

        // ログインしていない場合
        if (userDetails == null) {
            return "redirect:/login";
        }

        // 退会への同意を確認
        if (!agreement) {
            model.addAttribute(
                    "error",
                    "退会するには注意事項への同意が必要です。");

            return "cancelMembership";
        }

        // ログイン中のユーザーIDを取得
        Integer userId = userDetails.getUserId();

        // 会員退会処理
        boolean result = userService.withdrawUser(userId);

        // 退会処理に失敗した場合
        if (!result) {
            model.addAttribute(
                    "error",
                    "退会処理に失敗しました。");

            return "cancelMembership";
        }

        // ログアウト処理
        SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();

        logoutHandler.logout(
                request,
                response,
                authentication);

        // 退会完了画面へ遷移
        return "redirect:/home";
    }
}
