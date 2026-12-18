package com.recurrent.projectA.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.entity.AllergenMaster;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.entity.UserAllergen;
import com.recurrent.projectA.repository.AllergenMasterRepository;
import com.recurrent.projectA.repository.UserAllergenRepository;
import com.recurrent.projectA.repository.UserRepository;

/**
 * ユーザーのアレルギー情報を管理するServiceクラス。
 *
 * アレルゲンマスタの取得および
 * ユーザーアレルギー情報の登録・取得を行う。
 */
@Service
public class UserAllergenService {

	// アレルギーなしのアレルゲンID
	private static final Integer NO_ALLERGY_ID = 99;

	private final UserRepository userRepository;

	private final UserAllergenRepository userAllergenRepository;

	private final AllergenMasterRepository allergenMasterRepository;

	/**
	 * コンストラクタ
	 */
	public UserAllergenService(
			UserRepository userRepository,
			UserAllergenRepository userAllergenRepository,
			AllergenMasterRepository allergenMasterRepository) {

		this.userRepository = userRepository;
		this.userAllergenRepository = userAllergenRepository;
		this.allergenMasterRepository = allergenMasterRepository;
	}

	/**
	 * 画面表示用のアレルゲンマスタを取得する。
	 *
	 * @return アレルゲン一覧
	 */
	public List<AllergenMaster> findAllAllergens() {

		return allergenMasterRepository
				.findByAllergenIdNotOrderByAllergenIdAsc(
						NO_ALLERGY_ID);
	}

	/**
	 * ユーザーの登録済みアレルギー情報を取得する。
	 *
	 * @param userId ユーザーID
	 * @return ユーザーアレルゲン一覧
	 */
	public List<UserAllergen> findByUserId(Integer userId) {

		return userAllergenRepository
				.findByUser_UserId(userId);
	}

	/**
	 * ユーザーのアレルギー情報を登録する。
	 *
	 * @param userId ユーザーID
	 * @param allergyStatus アレルギーの有無
	 * @param allergenIds 選択されたアレルゲンID一覧
	 */
	@Transactional
	public void registerAllergens(
			Integer userId,
			String allergyStatus,
			List<Integer> allergenIds) {

		// ユーザー情報を取得
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException(
						"ユーザー情報が存在しません。"));

		// 登録対象のアレルゲン一覧
		List<AllergenMaster> allergenList = new ArrayList<>();

		// アレルギーの有無が未指定の場合
		if (allergyStatus == null) {

			throw new IllegalArgumentException(
					"アレルギーの有無を選択してください。");
		}

		switch (allergyStatus) {

			// アレルギーあり
			case "yes":

				// アレルゲンが未選択の場合
				if (allergenIds == null || allergenIds.isEmpty()) {

					throw new IllegalArgumentException(
							"アレルギー食品を1つ以上選択してください。");
				}

				// 重複したアレルゲンIDを除外
				List<Integer> selectedIds = allergenIds.stream()
						.distinct()
						.toList();

				// 「アレルギーなし」が含まれている場合
				if (selectedIds.contains(NO_ALLERGY_ID)) {

					throw new IllegalArgumentException(
							"アレルギー情報が正しくありません。");
				}

				// アレルゲンマスタから取得
				allergenList = allergenMasterRepository
						.findAllById(selectedIds);

				// 存在しないアレルゲンIDが含まれている場合
				if (allergenList.size() != selectedIds.size()) {

					throw new IllegalArgumentException(
							"存在しないアレルギー食品が選択されています。");
				}

				break;

			// アレルギーなし
			case "no":

				AllergenMaster noAllergy = allergenMasterRepository
						.findById(NO_ALLERGY_ID)
						.orElseThrow(() -> new IllegalArgumentException(
								"アレルゲンマスタが存在しません。"));

				allergenList.add(noAllergy);

				break;

			// 未回答
			case "unanswered":

				// アレルゲンは登録しない
				break;

			// 不正な選択状態
			default:

				throw new IllegalArgumentException(
						"アレルギーの有無が正しくありません。");
		}

		// 登録済みのアレルギー情報を削除
		userAllergenRepository.deleteByUser_UserId(userId);

		// 登録用のユーザーアレルゲン一覧
		List<UserAllergen> userAllergenList = new ArrayList<>();

		// 登録情報を生成
		for (AllergenMaster allergen : allergenList) {

			UserAllergen userAllergen = new UserAllergen();

			userAllergen.setUser(user);
			userAllergen.setAllergen(allergen);

			userAllergenList.add(userAllergen);
		}

		// アレルギー情報を一括登録
		if (!userAllergenList.isEmpty()) {

			userAllergenRepository.saveAll(userAllergenList);
		}
	}
}