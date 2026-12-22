package com.recurrent.projectA.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.CartService;
import com.recurrent.projectA.service.OrderService;
import com.recurrent.projectA.service.StockService;

@Controller
public class OrderController {

	private final OrderService orderService;
	private final CartService cartService;
	private final StockService stockService;

	// コンストラクタインジェクション
	public OrderController(
			OrderService orderService,
			CartService cartService,
			StockService stockService) {

		this.orderService = orderService;
		this.cartService = cartService;
		this.stockService = stockService;
	}

	/**
	 * 注文履歴画面
	 */
	@GetMapping("/orderHistory")
	public String orderHistory(
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {

		// 未ログインの場合
		if (userDetails == null) {
			return "redirect:/login";
		}

		model.addAttribute(
				"orderHistoryList",
				orderService.findByUserId(
						userDetails.getUserId()));

		return "orderHistory";
	}

	/**
	 * 注文詳細画面
	 */
	@GetMapping("/orderDetail")
	public String orderDetail(
			@RequestParam("orderId") Integer orderId,
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {

		// 未ログインの場合
		if (userDetails == null) {
			return "redirect:/login";
		}

		OrderDto order = orderService.findByOrderId(orderId);

		// 注文が存在しない、または本人の注文でない場合
		if (order == null
				|| !order.getUserId().equals(
						userDetails.getUserId())) {

			return "redirect:/orderHistory";
		}

		model.addAttribute("order", order);

		return "orderDetail";
	}

	/**
	 * 注文確認画面への遷移処理
	 */
	@GetMapping("/order/confirm")
	public String orderConfirm(
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		// 未ログインの場合
		if (userDetails == null) {
			return "redirect:/login";
		}

		// DBから最新のカート情報を取得
		List<CartOrderDto> cartItems = cartService.getCart(userDetails.getUserId());

		// カートが空の場合
		if (cartItems == null || cartItems.isEmpty()) {

			redirectAttributes.addFlashAttribute(
					"errorMessage",
					"カートに商品が入っていません。");

			return "redirect:/cart";
		}

		try {

			// カート全体の在庫チェック
			stockService.checkStock(cartItems);

		} catch (IllegalArgumentException e) {

			// エラーモーダルのタイトル
			redirectAttributes.addFlashAttribute(
					"errorTitle",
					"注文内容をご確認ください");

			// エラーメッセージ
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage());

			// 操作案内
			redirectAttributes.addFlashAttribute(
					"errorGuide",
					"注文内容を変更して、再度お試しください。");

			// カート画面へ戻る
			return "redirect:/cart";
		}

		// 最新のカート情報をセッションに保存
		session.setAttribute("cartItems", cartItems);

		// 注文確認画面へ遷移
		return "redirect:/orderConfirm";
	}

	// 注文確定処理
	@PostMapping("/order/confirm")
	public String confirmOrder(
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		// 未ログインの場合
		if (userDetails == null) {
			return "redirect:/login";
		}

		// DBから最新のカート情報を取得
		List<CartOrderDto> cartItems = cartService.getCart(userDetails.getUserId());

		// カートが空の場合
		if (cartItems == null || cartItems.isEmpty()) {

			redirectAttributes.addFlashAttribute(
					"errorMessage",
					"カートに商品が入っていません。");

			return "redirect:/cart";
		}

		// 支払方法IDを取得
		Integer paymentMethodId = (Integer) session.getAttribute("paymentMethodId");

		// 支払方法が未選択の場合
		if (paymentMethodId == null) {

			redirectAttributes.addFlashAttribute(
					"errorMessage",
					"支払方法を選択してください。");

			return "redirect:/payment";
		}

		// 配送先情報を取得
		@SuppressWarnings("unchecked")
		Map<String, String> shippingAddress = (Map<String, String>) session.getAttribute("shippingAddress");

		// 配送先情報を保存したユーザーIDを取得
		Integer shippingUserId = (Integer) session.getAttribute("shippingUserId");

		// 別ユーザーの配送先情報は使用しない
		if (!userDetails.getUserId().equals(shippingUserId)) {

			shippingAddress = null;
		}

		try {

			// 注文情報の登録・在庫減算
			Integer orderId = orderService.createOrder(
					userDetails.getUserId(),
					cartItems,
					paymentMethodId,
					shippingAddress);

			// 注文成功後にセッション情報を削除
			session.removeAttribute("cartItems");
			session.removeAttribute("paymentMethodId");
			session.removeAttribute("paymentMethodName");
			session.removeAttribute("shippingAddress");
			session.removeAttribute("shippingUserId");

			// 注文IDを設定
			redirectAttributes.addAttribute(
					"orderId", orderId);

			// 注文完了画面へ遷移
			return "redirect:/order/complete";

		} catch (IllegalArgumentException e) {

			// エラーモーダルのタイトル
			redirectAttributes.addFlashAttribute(
					"errorTitle",
					"注文を確定できませんでした");

			// エラーメッセージ
			redirectAttributes.addFlashAttribute(
					"errorMessage",
					e.getMessage());

			// 操作案内
			redirectAttributes.addFlashAttribute(
					"errorGuide",
					"カートに戻り、注文内容をご確認ください。");

			// 注文確定エラーフラグ
			redirectAttributes.addFlashAttribute(
					"orderConfirmError", true);

			// 注文内容確認画面へリダイレクト
			return "redirect:/orderConfirm";
		}
	}

	/**
	 * 注文完了画面
	 */
	@GetMapping("/order/complete")
	public String orderComplete(
			@RequestParam("orderId") Integer orderId,
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {

		// 未ログインの場合
		if (userDetails == null) {
			return "redirect:/login";
		}

		// 注文情報を取得
		OrderDto order = orderService.findByOrderId(orderId);

		// 注文が存在しない、または本人の注文でない場合
		if (order == null
				|| !order.getUserId().equals(
						userDetails.getUserId())) {

			return "redirect:/orderHistory";
		}

		model.addAttribute("order", order);

		return "orderComplete";
	}

	/**
	 * 再注文処理
	 * 過去の注文内容で既存カートを上書きする
	 */
	@PostMapping("/order/reorder")
	public String reorder(
			@RequestParam("orderId") Integer orderId,
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		// 未ログインの場合
		if (userDetails == null) {
			return "redirect:/login";
		}

		try {

			// 過去の注文情報を取得
			OrderDto order = orderService.findByOrderId(orderId);

			// 注文が存在しない、または本人の注文でない場合
			if (order == null
					|| !userDetails.getUserId().equals(
							order.getUserId())) {

				return "redirect:/orderHistory";
			}

			// 過去の注文内容でカートを上書き保存
			List<CartOrderDto> cartItems = cartService.reorder(
					userDetails.getUserId(),
					order);

			// セッションにも反映
			session.setAttribute("cartItems", cartItems);

			// 支払方法をリセット
			session.removeAttribute("paymentMethodId");
			session.removeAttribute("paymentMethodName");

			// 成功メッセージ
			redirectAttributes.addFlashAttribute(
					"successMessage",
					"過去の注文内容をカートに反映しました。");

			// カート画面へ遷移
			return "redirect:/cart";

		} catch (IllegalArgumentException e) {

			// エラーモーダルのタイトル
			redirectAttributes.addFlashAttribute(
					"errorTitle",
					"再注文できませんでした");

			// エラーメッセージ
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage());

			// 操作案内
			redirectAttributes.addFlashAttribute(
					"errorGuide",
					"商品一覧から改めて商品をお選びください。");

			// 注文詳細画面へ戻る
			return "redirect:/orderDetail?orderId=" + orderId;
		}
	}
}