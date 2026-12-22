package com.recurrent.projectA.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectA.dto.AllergyCheckResultDto;
import com.recurrent.projectA.dto.CartAddFormDto;
import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.security.UserDetailsImpl;
import com.recurrent.projectA.service.CartService;
import com.recurrent.projectA.service.StockService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;

	private static final String SESSION_CART_KEY = "cartItems";

	private final StockService stockService;

	// カート画面の表示
	@GetMapping
	public String showCart(
			HttpSession session,
			Model model,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {

		List<CartOrderDto> cartItems = getCartItems(session, userDetails);

		int totalPrice = cartItems.stream()
				.mapToInt(CartOrderDto::getSubtotal)
				.sum();

		// アレルギーチェック
		if (!cartItems.isEmpty() && userDetails != null) {

			AllergyCheckResultDto allergyCheck = cartService.checkAllergies(
					userDetails.getUserId(), cartItems);

			model.addAttribute("allergyCheck", allergyCheck);
		}

		model.addAttribute("cartItems", cartItems);
		model.addAttribute("totalPrice", totalPrice);

		return "cart";
	}

	// カートへの商品追加・編集
	@PostMapping("/add")
	public String addToCart(
			@ModelAttribute CartAddFormDto form,
			@RequestParam(value = "editIndex", required = false) Integer editIndex,
			HttpSession session,
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {

		boolean hasIngredient = form.getIngredientQuantities() != null
				&& form.getIngredientQuantities().values().stream()
						.anyMatch(q -> q != null && q > 0);

		try {

			// 食材が選択されていない場合
			if (!hasIngredient) {

				throw new IllegalArgumentException(
						"※具材は最低でも１個選択してください");
			}

			// カート追加用DTOを生成
			CartOrderDto newOrder = cartService.createCartOrder(form);

			// 変更前のカート情報を取得
			List<CartOrderDto> beforeItems = getCartItems(session, userDetails);

			// 変更後のカート情報を作成
			List<CartOrderDto> cartItems = new ArrayList<>(beforeItems);

			// 編集の場合
			if (editIndex != null) {

				// 編集対象の確認
				if (editIndex < 0
						|| editIndex >= cartItems.size()) {

					throw new IllegalArgumentException(
							"編集対象の商品が見つかりません。");
				}

				// 変更前の杯数を引き継ぐ
				int oldQty = cartItems.get(editIndex).getQuantity();

				newOrder.setQuantity(oldQty);
				newOrder.setSubtotal(
						newOrder.getTotalPrice() * oldQty);

				// 編集後の料理に置き換える
				cartItems.set(editIndex, newOrder);

			} else {

				// 新規追加の場合
				cartItems.add(newOrder);
			}

			// 在庫チェック
			stockService.checkStockChange(
					beforeItems, cartItems);

			// 在庫チェック成功後にカート内容を保存
			saveCartItems(session, userDetails, cartItems);

			return "redirect:/cart";

		} catch (IllegalArgumentException e) {

			// 新規追加・編集に応じてタイトルを設定
			redirectAttributes.addFlashAttribute(
					"errorTitle",
					editIndex == null
							? "カートに追加できませんでした"
							: "注文内容を変更できませんでした");

			// エラーメッセージ
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage());

			// 操作案内
			redirectAttributes.addFlashAttribute(
					"errorGuide",
					"選択内容をご確認のうえ、再度お試しください。");

			// 選択済みのスープを維持
			redirectAttributes.addFlashAttribute(
					"presetSoupId", form.getSoupId());

			// 選択済みの辛さを維持
			redirectAttributes.addFlashAttribute(
					"presetSpicyLevel", form.getSpicyLevel());

			// 選択済みの食材数量を維持
			redirectAttributes.addFlashAttribute(
					"presetQuantities",
					form.getIngredientQuantities());

			// 編集中の場合は編集対象を維持
			if (editIndex != null) {

				redirectAttributes.addFlashAttribute(
						"editIndex", editIndex);
			}

			return "redirect:/products";
		}
	}

	// 注文杯数の変更
	@PostMapping("/updateQuantity")
	public String updateQuantity(
			@RequestParam("index") int index,
			@RequestParam("delta") int delta,
			HttpSession session,
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {

		// 変更前のカート情報を取得
		List<CartOrderDto> beforeItems = getCartItems(session, userDetails);

		// 指定された番号が正しいか確認
		if (index < 0 || index >= beforeItems.size()) {

			return "redirect:/cart";
		}

		try {

			// 変更後のカート情報を作成
			List<CartOrderDto> cartItems = new ArrayList<>(beforeItems);

			// 変更対象の料理を取得
			CartOrderDto beforeOrder = beforeItems.get(index);

			// 変更対象のDTOをコピー
			CartOrderDto order = copyCartOrder(beforeOrder);

			// 現在の杯数を取得
			int currentQuantity = order.getQuantity() != null
					? order.getQuantity()
					: 1;

			// 変更後の杯数を計算
			long calculatedQuantity = (long) currentQuantity + delta;

			if (calculatedQuantity > Integer.MAX_VALUE) {

				throw new IllegalArgumentException(
						"注文数量が正しくありません。");
			}

			int newQuantity = (int) Math.max(1L, calculatedQuantity);

			// 変更後の杯数を設定
			order.setQuantity(newQuantity);

			// 1杯あたりの金額を取得
			int unitPrice = order.getTotalPrice() != null
					? order.getTotalPrice()
					: 0;

			// 小計を計算
			long subtotal = (long) unitPrice * newQuantity;

			if (subtotal > Integer.MAX_VALUE) {

				throw new IllegalArgumentException(
						"注文金額が上限を超えています。");
			}

			order.setSubtotal((int) subtotal);

			// 変更後の料理に置き換える
			cartItems.set(index, order);

			// 杯数が増加する場合のみ在庫チェック
			if (newQuantity > currentQuantity) {

				stockService.checkStockChange(
						beforeItems, cartItems);
			}

			// カート内容を保存
			saveCartItems(session, userDetails, cartItems);

		} catch (IllegalArgumentException e) {

			// エラーモーダルのタイトル
			redirectAttributes.addFlashAttribute(
					"errorTitle",
					"注文数量を変更できませんでした");

			// エラーメッセージ
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage());

			// 操作案内
			redirectAttributes.addFlashAttribute(
					"errorGuide",
					"料理の内容または注文数量をご確認ください。");
		}

		return "redirect:/cart";
	}

	// カートを空にする
	@PostMapping("/clear")
	public String clearCart(
			HttpSession session,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {

		// ログイン済みの場合はDBから削除
		if (userDetails != null) {

			cartService.clearCart(userDetails.getUserId());
		}

		// セッションからも削除
		session.removeAttribute(SESSION_CART_KEY);

		return "redirect:/cart";
	}

	// カート内の注文を1件削除
	@PostMapping("/remove")
	public String removeCartItem(
			@RequestParam("index") int index,
			HttpSession session,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {

		List<CartOrderDto> cartItems = getCartItems(session, userDetails);

		// 指定された番号が正しいか確認
		if (index < 0 || index >= cartItems.size()) {
			return "redirect:/cart";
		}

		// 指定された注文だけ削除
		cartItems.remove(index);

		// 削除後のカート内容を保存
		saveCartItems(session, userDetails, cartItems);

		return "redirect:/cart";
	}

	// カート内の商品を編集
	@GetMapping("/edit")
	public String editCartItem(
			@RequestParam("index") int index,
			HttpSession session,
			@AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {

		List<CartOrderDto> cartItems = getCartItems(session, userDetails);

		if (index < 0 || index >= cartItems.size()) {
			return "redirect:/cart";
		}

		CartOrderDto targetOrder = cartItems.get(index);

		Map<Integer, Integer> presetQuantities = new HashMap<>();

		for (CartIngredientDto ing : targetOrder.getIngredients()) {

			presetQuantities.put(
					ing.getIngredientId(), ing.getQuantity());
		}

		redirectAttributes.addFlashAttribute("editIndex", index);

		redirectAttributes.addFlashAttribute(
				"presetSoupId", targetOrder.getSoupId());

		redirectAttributes.addFlashAttribute(
				"presetSpicyLevel", targetOrder.getSpicyLevelValue());

		redirectAttributes.addFlashAttribute(
				"presetQuantities", presetQuantities);

		return "redirect:/products";
	}

	// カート内容の取得
	private List<CartOrderDto> getCartItems(
			HttpSession session,
			UserDetailsImpl userDetails) {

		// ログイン済みの場合はDBから取得
		if (userDetails != null) {

			List<CartOrderDto> cartItems = cartService.getCart(userDetails.getUserId());

			// 既存のセッション利用処理との互換性を維持
			session.setAttribute(SESSION_CART_KEY, cartItems);

			return cartItems;
		}

		// 未ログインの場合はセッションから取得
		@SuppressWarnings("unchecked")
		List<CartOrderDto> cartItems = (List<CartOrderDto>) session.getAttribute(SESSION_CART_KEY);

		if (cartItems == null) {

			cartItems = new ArrayList<>();
		}

		return cartItems;
	}

	// カート内容の保存
	private void saveCartItems(
			HttpSession session,
			UserDetailsImpl userDetails,
			List<CartOrderDto> cartItems) {

		// ログイン済みの場合はDBに保存
		if (userDetails != null) {

			cartService.saveCart(
					userDetails.getUserId(), cartItems);
		}

		// セッションにも保存
		session.setAttribute(SESSION_CART_KEY, cartItems);
	}

	/**
	 * カート内の料理情報をコピーする。
	 *
	 * @param source コピー元の料理情報
	 * @return コピーした料理情報
	 */
	private CartOrderDto copyCartOrder(CartOrderDto source) {

		CartOrderDto copy = new CartOrderDto();

		copy.setSoupId(source.getSoupId());
		copy.setSoupName(source.getSoupName());
		copy.setSpicyLevelValue(source.getSpicyLevelValue());
		copy.setSpicyLevel(source.getSpicyLevel());
		copy.setQuantity(source.getQuantity());
		copy.setTotalPrice(source.getTotalPrice());
		copy.setTotalCalories(source.getTotalCalories());
		copy.setSubtotal(source.getSubtotal());

		// 食材情報をコピー
		List<CartIngredientDto> ingredients = new ArrayList<>();

		if (source.getIngredients() != null) {

			for (CartIngredientDto ingredient : source.getIngredients()) {

				CartIngredientDto ingredientCopy = new CartIngredientDto();

				ingredientCopy.setIngredientId(
						ingredient.getIngredientId());

				ingredientCopy.setIngredientName(
						ingredient.getIngredientName());

				ingredientCopy.setUnitPrice(
						ingredient.getUnitPrice());

				ingredientCopy.setCalories(
						ingredient.getCalories());

				ingredientCopy.setQuantity(
						ingredient.getQuantity());

				ingredients.add(ingredientCopy);
			}
		}

		copy.setIngredients(ingredients);

		return copy;
	}
}