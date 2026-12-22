package com.recurrent.projectA.controller;

import java.util.Comparator;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.AdminRegisterDto;
import com.recurrent.projectA.dto.DeliveryDto;
import com.recurrent.projectA.dto.MemberListDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.dto.ProductFormDto;
import com.recurrent.projectA.dto.ProductListDto;
import com.recurrent.projectA.service.AdminService;
import com.recurrent.projectA.service.OrderService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final AdminService adminService;
	private final OrderService orderService;

	public AdminController(AdminService adminService, OrderService orderService) {
		this.adminService = adminService;
		this.orderService = orderService;
	}

	/**
	 * 管理者ログイン画面を表示する。
	 *
	 * ログイン失敗時は、入力されたメールアドレスを再表示する。
	 *
	 * @param session セッション情報
	 * @param model 画面表示用のModel
	 * @return 管理者ログイン画面
	 */
	@GetMapping("/login")
	public String login(
			HttpSession session,
			Model model) {

		// セッションからメールアドレスを取得
		String email = (String) session.getAttribute("adminLoginEmail");

		// メールアドレスを画面表示用に設定
		model.addAttribute("email", email);

		// セッションからメールアドレスを削除
		session.removeAttribute("adminLoginEmail");

		return "admin/login";
	}

	// 管理者ホーム画面
	@GetMapping("/home")
	public String home() {
		return "admin/home";
	}

	// 会員一覧画面
	@GetMapping("/memberList")
	public String memberList(Model model) {

		model.addAttribute(
				"memberList",
				adminService.getMemberList());

		return "admin/memberList";
	}

	// 会員詳細画面
	@GetMapping("/memberDetail/{id}")
	public String memberDetail(
			@PathVariable("id") Integer id,
			Model model) {

		MemberListDto member = adminService.getMemberById(id);

		if (member == null) {
			return "redirect:/admin/memberList";
		}

		model.addAttribute("member", member);

		return "admin/memberDetail";
	}

	// 会員削除完了画面
	@GetMapping("/memberDeleteComplete")
	public String memberDeleteComplete() {
		return "admin/memberDeleteComplete";
	}

	/**
	 * 商品一覧画面を表示する。
	 *
	 * スープ・食材の商品一覧および
	 * 食材カテゴリマスタの情報を取得する。
	 *
	 * @param model 画面表示用のModel
	 * @return 商品一覧画面
	 */
	@GetMapping("/productList")
	public String productList(Model model) {

		// 商品一覧を取得
		model.addAttribute(
				"productList",
				adminService.getProductList());

		// 食材カテゴリ一覧を取得
		model.addAttribute(
				"ingredientCategoryList",
				adminService.getIngredientCategoryList());

		return "admin/productList";
	}

	/**
	 * 商品追加画面を表示する。
	 *
	 * @param model 画面表示用のModel
	 * @return 商品追加画面
	 */
	@GetMapping("/productAdd")
	public String productAdd(Model model) {

		// 商品登録用DTOの生成
		model.addAttribute(
				"productFormDto",
				new ProductFormDto());

		// 食材カテゴリ一覧を取得
		model.addAttribute(
				"ingredientCategoryList",
				adminService.getIngredientCategoryList());

		// アレルゲン一覧を取得
		model.addAttribute(
				"allergenList",
				adminService.getAllergenList());

		return "admin/productAdd";
	}

	/**
	 * 商品追加画面から送信された商品情報を登録する。
	 *
	 * @param productFormDto 商品登録用DTO
	 * @param bindingResult  バインディング結果
	 * @param model          画面表示用のModel
	 * @return 遷移先の画面
	 */
	@PostMapping("/productAdd")
	public String productAdd(
			@ModelAttribute ProductFormDto productFormDto,
			BindingResult bindingResult,
			Model model) {

		// 食材カテゴリ一覧を取得
		model.addAttribute(
				"ingredientCategoryList",
				adminService.getIngredientCategoryList());

		// アレルゲン一覧を取得
		model.addAttribute(
				"allergenList",
				adminService.getAllergenList());

		// バインディングエラーのチェック
		if (bindingResult.hasErrors()) {

			model.addAttribute(
					"error",
					"入力内容を確認してください");

			return "admin/productAdd";
		}

		// 商品登録処理
		String error = adminService.registerProduct(
				productFormDto);

		// 商品登録エラーのチェック
		if (error != null) {

			model.addAttribute("error", error);

			return "admin/productAdd";
		}

		// 商品一覧画面へリダイレクト
		return "redirect:/admin/productList";
	}

	/**
	 * 商品編集画面を表示する。
	 *
	 * 商品種別と商品IDから既存の商品情報を取得し、
	 * 商品編集用DTOに設定する。
	 *
	 * @param category 商品種別
	 * @param id       商品ID
	 * @param model    画面表示用のModel
	 * @return 商品編集画面
	 */
	@GetMapping("/productEdit/{category}/{id}")
	public String productEdit(
			@PathVariable("category") Integer category,
			@PathVariable("id") Integer id,
			Model model) {

		// 編集対象の商品情報を取得
		ProductListDto product = adminService.getProductById(category, id);

		// 商品の存在チェック
		if (product == null) {
			return "redirect:/admin/productList";
		}

		// 商品編集用DTOの生成
		ProductFormDto productFormDto = new ProductFormDto();

		// 商品情報の設定
		productFormDto.setProductId(product.getProductId());
		productFormDto.setCategory(product.getCategory());
		productFormDto.setIngredientCategoryId(
				product.getIngredientCategoryId());
		productFormDto.setName(product.getName());
		productFormDto.setCalories(product.getCalories());
		productFormDto.setStock(product.getStock());
		productFormDto.setAllergy(product.getAllergy());
		productFormDto.setComment(product.getComment());
		productFormDto.setImageFileName(
				product.getImageFileName());

		// 論理削除フラグの設定
		productFormDto.setIsDeleted(product.getIsDeleted());

		// カテゴリ選択値の設定
		if (product.getCategory() == 1) {

			// スープの場合
			productFormDto.setCategorySelection("SOUP");

		} else if (product.getCategory() == 3) {

			// 食材の場合
			productFormDto.setCategorySelection(
					"INGREDIENT_" + product.getIngredientCategoryId());
		}

		// 商品編集用DTOを設定
		model.addAttribute(
				"productFormDto",
				productFormDto);

		// 食材カテゴリ一覧を取得
		model.addAttribute(
				"ingredientCategoryList",
				adminService.getIngredientCategoryList());

		// アレルゲン一覧を取得
		model.addAttribute(
				"allergenList",
				adminService.getAllergenList());

		return "admin/productEdit";
	}

	/**
	 * 商品編集画面から送信された商品情報を更新する。
	 *
	 * @param category           更新対象の商品種別
	 * @param id                 更新対象の商品ID
	 * @param productFormDto     商品編集用DTO
	 * @param bindingResult      バインディング結果
	 * @param model              画面表示用のModel
	 * @param redirectAttributes リダイレクト用の属性
	 * @return 遷移先の画面
	 */
	@PostMapping("/productEdit/{category}/{id}")
	public String productEdit(
			@PathVariable("category") Integer category,
			@PathVariable("id") Integer id,
			@ModelAttribute ProductFormDto productFormDto,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {

		// 更新対象の商品情報を取得
		ProductListDto product = adminService.getProductById(category, id);

		// 商品の存在チェック
		if (product == null) {
			return "redirect:/admin/productList";
		}

		// 削除済み商品の更新を禁止
		if (Boolean.TRUE.equals(product.getIsDeleted())) {

			redirectAttributes.addFlashAttribute(
					"error",
					"削除済みの商品は更新できません。");

			return "redirect:/admin/productEdit/" + category + "/" + id;
		}

		// URLから取得した商品識別情報を設定
		productFormDto.setProductId(product.getProductId());
		productFormDto.setCategory(product.getCategory());

		// DBから取得した論理削除フラグを設定
		productFormDto.setIsDeleted(product.getIsDeleted());

		// 現在の画像ファイル名を設定
		productFormDto.setImageFileName(
				product.getImageFileName());

		// 食材カテゴリ一覧を取得
		model.addAttribute(
				"ingredientCategoryList",
				adminService.getIngredientCategoryList());

		// アレルゲン一覧を取得
		model.addAttribute(
				"allergenList",
				adminService.getAllergenList());

		// バインディングエラーのチェック
		if (bindingResult.hasErrors()) {

			model.addAttribute(
					"error",
					"入力内容を確認してください");

			return "admin/productEdit";
		}

		// 商品情報の更新
		String error = adminService.updateProduct(
				productFormDto);

		// 商品更新エラーのチェック
		if (error != null) {

			// 更新対象の商品種別を復元
			productFormDto.setCategory(product.getCategory());

			model.addAttribute("error", error);

			return "admin/productEdit";
		}

		// 商品一覧画面へリダイレクト
		return "redirect:/admin/productList";
	}

	// 管理者登録画面
	@GetMapping("/register")
	public String register(Model model) {

		model.addAttribute(
				"adminRegisterDto",
				new AdminRegisterDto());

		return "admin/adminRegister";
	}

	// 管理者登録処理
	@PostMapping("/register")
	public String register(
			@Valid @ModelAttribute AdminRegisterDto adminRegisterDto,
			BindingResult bindingResult,
			Model model) {

		// 管理者登録処理
		adminService.registerAdmin(
				adminRegisterDto,
				bindingResult);

		// 入力エラーが存在する場合
		if (bindingResult.hasErrors()) {

			// パスワードをクリア
			adminRegisterDto.setPassword(null);
			adminRegisterDto.setConfirmPassword(null);

			// 管理者登録画面を再表示
			return "admin/adminRegister";
		}

		// 管理者登録完了画面へ遷移
		return "redirect:/admin/registerComplete";
	}

	// 管理者登録完了画面
	@GetMapping("/registerComplete")
	public String registerComplete() {
		return "admin/adminRegisterComplete";
	}

	// 注文一覧画面
	@GetMapping("/orderList")
	public String orderList(Model model) {

		List<OrderDto> orderList = orderService.findAll();
		orderList.sort(Comparator.comparing(OrderDto::getOrderId).reversed());

		model.addAttribute(
				"orderList",
				orderList);

		return "admin/orderList";
	}

	// 注文詳細画面
	@GetMapping("/orderDetail/{id}")
	public String orderDetail(
			@PathVariable("id") Integer id,
			Model model) {

		// 注文情報を取得
		OrderDto order = orderService.findByOrderId(id);

		// 注文情報の存在チェック
		if (order == null) {
			return "redirect:/admin/orderList";
		}

		// 注文DTOから配達DTOを取得
		DeliveryDto deliveryDto = order.getDeliveryDto();

		// 配達情報が存在しない場合
		if (deliveryDto == null) {
			deliveryDto = new DeliveryDto();
			deliveryDto.setOrderId(order.getOrderId());
		}

		// 画面表示用データを設定
		model.addAttribute("order", order);
		model.addAttribute("deliveryDto", deliveryDto);

		return "admin/orderDetail";
	}

	// 配達・注文ステータス更新処理
	@PostMapping("/orderDetail")
	public String orderDetail(
			@ModelAttribute DeliveryDto deliveryDto,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {

		// 注文IDを取得
		Integer orderId = deliveryDto.getOrderId();

		// 注文IDの入力チェック
		if (orderId == null || orderId <= 0) {
			return "redirect:/admin/orderList";
		}

		// バインディングエラーチェック
		if (bindingResult.hasErrors()) {

			redirectAttributes.addFlashAttribute(
					"error",
					"入力内容を確認してください。");

			return "redirect:/admin/orderDetail/" + orderId;
		}

		// 配達・注文ステータス更新処理
		String error = orderService.updateDeliveryStatus(deliveryDto);

		// 更新エラーチェック
		if (error != null) {

			redirectAttributes.addFlashAttribute("error", error);

			return "redirect:/admin/orderDetail/" + orderId;
		}

		// 更新完了メッセージ
		redirectAttributes.addFlashAttribute(
				"message",
				"配達ステータスと注文ステータスを更新しました。");

		// 注文詳細画面にリダイレクト
		return "redirect:/admin/orderDetail/" + orderId;
	}

	// 商品削除処理
	@PostMapping("/productDelete")
	public String productDelete(
			@RequestParam(name = "category", required = false) Integer category,
			@RequestParam(name = "productId", required = false) Integer productId,
			RedirectAttributes redirectAttributes) {

		// 商品IDの入力チェック
		if (productId == null || productId <= 0) {

			redirectAttributes.addFlashAttribute(
					"error",
					"商品IDが正しくありません。");

			return "redirect:/admin/productList";
		}

		// 商品区分の入力チェック
		if (category == null || (category != 1 && category != 3)) {

			redirectAttributes.addFlashAttribute(
					"error",
					"商品区分が正しくありません。");

			return "redirect:/admin/productList";
		}

		// 商品の論理削除
		boolean result = adminService.deleteProduct(category, productId);

		// 削除に失敗した場合
		if (!result) {

			redirectAttributes.addFlashAttribute(
					"error",
					"商品の削除に失敗しました。");

			return "redirect:/admin/productList";
		}

		// 削除完了メッセージ
		redirectAttributes.addFlashAttribute(
				"message",
				"商品の削除が完了しました。");

		// 商品一覧画面へ遷移
		return "redirect:/admin/productList";
	}

	/**
	 * 指定された商品の論理削除を解除する。
	 *
	 * @param category           商品種別（1：スープ、3：食材）
	 * @param productId          商品ID
	 * @param redirectAttributes リダイレクト用の属性
	 * @return 遷移先の画面
	 */
	@PostMapping("/productRestore")
	public String productRestore(
			@RequestParam(name = "category", required = false) Integer category,
			@RequestParam(name = "productId", required = false) Integer productId,
			RedirectAttributes redirectAttributes) {

		// 商品IDの入力チェック
		if (productId == null || productId <= 0) {

			redirectAttributes.addFlashAttribute(
					"error",
					"商品IDが正しくありません。");

			return "redirect:/admin/productList";
		}

		// 商品区分の入力チェック
		if (category == null || (category != 1 && category != 3)) {

			redirectAttributes.addFlashAttribute(
					"error",
					"商品区分が正しくありません。");

			return "redirect:/admin/productList";
		}

		// 商品の論理削除解除
		boolean result = adminService.restoreProduct(category, productId);

		// 論理削除解除に失敗した場合
		if (!result) {

			redirectAttributes.addFlashAttribute(
					"error",
					"商品の追加に失敗しました。");

			return "redirect:/admin/productList";
		}

		// 追加完了メッセージ
		redirectAttributes.addFlashAttribute(
				"message",
				"商品の追加が完了しました。");

		// 商品一覧画面へ遷移
		return "redirect:/admin/productList";
	}

	// 会員削除処理
	@PostMapping("/memberDelete")
	public String memberDelete(
			@RequestParam(name = "memberId", required = false) Integer memberId,
			RedirectAttributes redirectAttributes) {

		// 会員IDが不正な場合
		if (memberId == null || memberId <= 0) {
			redirectAttributes.addFlashAttribute(
					"error",
					"会員IDが不正です。");

			return "redirect:/admin/memberList";
		}

		// 会員の論理削除
		boolean result = adminService.deleteMember(memberId);

		// 削除に失敗した場合
		if (!result) {
			redirectAttributes.addFlashAttribute(
					"error",
					"会員の削除に失敗しました。");

			return "redirect:/admin/memberList";
		}

		// 会員削除完了画面へ遷移
		return "redirect:/admin/memberDeleteComplete";
	}
}
