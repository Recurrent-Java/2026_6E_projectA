package com.recurrent.projectA.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.SoupRepository;

/**
 * 食材・スープの在庫情報を管理するServiceクラス。
 */
@Service
public class StockService {

	private final IngredientRepository ingredientRepository;
	private final SoupRepository soupRepository;

	/**
	 * コンストラクタインジェクション
	 */
	public StockService(
			IngredientRepository ingredientRepository,
			SoupRepository soupRepository) {

		this.ingredientRepository = ingredientRepository;
		this.soupRepository = soupRepository;
	}

	/**
	 * カート全体の在庫数量を確認する。
	 *
	 * @param cartItems カート情報
	 */
	@Transactional(readOnly = true)
	public void checkStock(List<CartOrderDto> cartItems) {

		processStock(cartItems, false);
	}

	/**
	 * カート全体の在庫数量を確認し、在庫を減算する。
	 *
	 * @param cartItems カート情報
	 */
	@Transactional
	public void decreaseStock(List<CartOrderDto> cartItems) {

		processStock(cartItems, true);
	}

	/**
	 * カート変更によって在庫超過が発生・悪化しないか確認する。
	 *
	 * @param beforeItems 変更前のカート情報
	 * @param afterItems 変更後のカート情報
	 */
	@Transactional(readOnly = true)
	public void checkStockChange(
			List<CartOrderDto> beforeItems,
			List<CartOrderDto> afterItems) {

		Map<Integer, Long> beforeSoups = calculateSoupQuantities(beforeItems);

		Map<Integer, Long> afterSoups = calculateSoupQuantities(afterItems);

		Map<Integer, Long> beforeIngredients = calculateIngredientQuantities(beforeItems);

		Map<Integer, Long> afterIngredients = calculateIngredientQuantities(afterItems);

		// 数量が増加したスープのみ確認
		for (Map.Entry<Integer, Long> entry : afterSoups.entrySet()) {

			Integer soupId = entry.getKey();
			long requiredQuantity = entry.getValue();

			long beforeQuantity = beforeSoups.getOrDefault(soupId, 0L);

			if (requiredQuantity <= beforeQuantity) {
				continue;
			}

			Soup soup = soupRepository.findById(soupId)
					.orElseThrow(() -> new IllegalArgumentException(
							"スープが見つかりません。"));

			validateStock(
					soup.getSoupName(),
					soup.getStockQuantity(),
					soup.getIsDeleted(),
					requiredQuantity);
		}

		// 数量が増加した食材のみ確認
		for (Map.Entry<Integer, Long> entry : afterIngredients.entrySet()) {

			Integer ingredientId = entry.getKey();
			long requiredQuantity = entry.getValue();

			long beforeQuantity = beforeIngredients.getOrDefault(ingredientId, 0L);

			if (requiredQuantity <= beforeQuantity) {
				continue;
			}

			Ingredient ingredient = ingredientRepository.findById(ingredientId)
					.orElseThrow(() -> new IllegalArgumentException(
							"食材が見つかりません。"));

			validateStock(
					ingredient.getIngredientName(),
					ingredient.getStockQuantity(),
					ingredient.getIsDeleted(),
					requiredQuantity);
		}
	}

	/**
	 * 在庫チェック・在庫減算の共通処理。
	 *
	 * @param cartItems カート情報
	 * @param decrease 在庫を減算する場合はtrue
	 */
	private void processStock(
			List<CartOrderDto> cartItems,
			boolean decrease) {

		// スープごとの必要数量を集計
		Map<Integer, Long> soupQuantities = calculateSoupQuantities(cartItems);

		// 食材ごとの必要数量を集計
		Map<Integer, Long> ingredientQuantities = calculateIngredientQuantities(cartItems);

		// スープの在庫チェック
		for (Map.Entry<Integer, Long> entry : soupQuantities.entrySet()) {

			Integer soupId = entry.getKey();
			long requiredQuantity = entry.getValue();

			// 在庫減算時はロックして取得
			Soup soup = (decrease
					? soupRepository.findByIdForUpdate(soupId)
					: soupRepository.findById(soupId))
							.orElseThrow(() -> new IllegalArgumentException(
									"スープが見つかりません。"));

			// 在庫数・販売状態を確認
			validateStock(
					soup.getSoupName(),
					soup.getStockQuantity(),
					soup.getIsDeleted(),
					requiredQuantity);

			// 在庫減算
			if (decrease) {

				soup.setStockQuantity(
						soup.getStockQuantity()
								- Math.toIntExact(requiredQuantity));

				soupRepository.save(soup);
			}
		}

		// 食材の在庫チェック
		for (Map.Entry<Integer, Long> entry : ingredientQuantities.entrySet()) {

			Integer ingredientId = entry.getKey();
			long requiredQuantity = entry.getValue();

			// 在庫減算時はロックして取得
			Ingredient ingredient = (decrease
					? ingredientRepository.findByIdForUpdate(ingredientId)
					: ingredientRepository.findById(ingredientId))
							.orElseThrow(() -> new IllegalArgumentException(
									"食材が見つかりません。"));

			// 在庫数・販売状態を確認
			validateStock(
					ingredient.getIngredientName(),
					ingredient.getStockQuantity(),
					ingredient.getIsDeleted(),
					requiredQuantity);

			// 在庫減算
			if (decrease) {

				ingredient.setStockQuantity(
						ingredient.getStockQuantity()
								- Math.toIntExact(requiredQuantity));

				ingredientRepository.save(ingredient);
			}
		}
	}

	/**
	 * スープごとの必要数量を集計する。
	 */
	private Map<Integer, Long> calculateSoupQuantities(
			List<CartOrderDto> cartItems) {

		Map<Integer, Long> quantities = new TreeMap<>();

		if (cartItems == null) {
			throw new IllegalArgumentException(
					"カート情報が正しくありません。");
		}

		for (CartOrderDto cartItem : cartItems) {

			validateCartItem(cartItem);

			// スープIDごとに料理の杯数を加算
			quantities.merge(
					cartItem.getSoupId(),
					cartItem.getQuantity().longValue(),
					Long::sum);
		}

		return quantities;
	}

	/**
	 * 食材ごとの必要数量を集計する。
	 */
	private Map<Integer, Long> calculateIngredientQuantities(
			List<CartOrderDto> cartItems) {

		Map<Integer, Long> quantities = new TreeMap<>();

		if (cartItems == null) {
			throw new IllegalArgumentException(
					"カート情報が正しくありません。");
		}

		for (CartOrderDto cartItem : cartItems) {

			validateCartItem(cartItem);

			for (CartIngredientDto ingredient : cartItem.getIngredients()) {

				// 食材情報の確認
				if (ingredient == null
						|| ingredient.getIngredientId() == null
						|| ingredient.getIngredientId() <= 0
						|| ingredient.getQuantity() == null
						|| ingredient.getQuantity() <= 0) {

					throw new IllegalArgumentException(
							"食材情報が正しくありません。");
				}

				// 食材の選択数量 × 料理の杯数
				long requiredQuantity = (long) ingredient.getQuantity()
						* cartItem.getQuantity();

				// 食材IDごとに必要数量を加算
				quantities.merge(
						ingredient.getIngredientId(),
						requiredQuantity,
						Long::sum);
			}
		}

		return quantities;
	}

	/**
	 * カート内の料理情報を確認する。
	 */
	private void validateCartItem(CartOrderDto cartItem) {

		if (cartItem == null
				|| cartItem.getSoupId() == null
				|| cartItem.getSoupId() <= 0
				|| cartItem.getQuantity() == null
				|| cartItem.getQuantity() <= 0
				|| cartItem.getIngredients() == null
				|| cartItem.getIngredients().isEmpty()) {

			throw new IllegalArgumentException(
					"カート内の商品情報が正しくありません。");
		}
	}

	/**
	 * 商品の在庫状況を確認する
	 *
	 * @param productName 商品名
	 * @param stockQuantity 現在の在庫数
	 * @param isDeleted 販売停止フラグ
	 * @param requiredQuantity 必要数量
	 */
	private void validateStock(
			String productName,
			Integer stockQuantity,
			Boolean isDeleted,
			long requiredQuantity) {

		// 販売停止チェック
		if (Boolean.TRUE.equals(isDeleted)) {

			throw new IllegalArgumentException(
					productName + "は現在販売を停止しております。");
		}

		// 現在の在庫数を取得
		int currentStock = stockQuantity == null ? 0 : stockQuantity;

		// 在庫不足チェック
		if (requiredQuantity > currentStock) {

			throw new IllegalArgumentException(
					productName + "の在庫が不足しています。");
		}
	}
}