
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

@Service
public class AllergyService {

    // アレルギーマスタRepository
    private final AllergenMasterRepository allergenMasterRepository;

    // ユーザーアレルギーRepository
    private final UserAllergenRepository userAllergenRepository;

    // ユーザーRepository
    private final UserRepository userRepository;

    // アレルギーなしを表すID
    private static final Integer NO_ALLERGY_ID = 99;

    // コンストラクタ
    public AllergyService(
            AllergenMasterRepository allergenMasterRepository,
            UserAllergenRepository userAllergenRepository,
            UserRepository userRepository) {

        this.allergenMasterRepository = allergenMasterRepository;
        this.userAllergenRepository = userAllergenRepository;
        this.userRepository = userRepository;
    }

    /**
     * ユーザーのアレルギーID一覧を取得
     */
    public List<Integer> getAllergenIds(Integer userId) {

        return userAllergenRepository.findAllergenIdsByUserId(userId);
    }

    /**
     * アレルギー情報を保存
     *
     * status:
     * yes        アレルギーあり
     * no         アレルギーなし
     * unanswered 未回答
     */
    @Transactional
    public void saveAllergies(
            Integer userId,
            String status,
            List<Integer> allergenIds) {

        // ユーザーを取得
        User user = userRepository
                .findByUserIdAndIsDeletedFalse(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("ユーザーが見つかりません。"));

        // 既存のアレルギー情報を削除
        userAllergenRepository.deleteByUser_UserId(userId);

        // アレルギーありの場合
        if ("yes".equals(status)) {

            if (allergenIds == null || allergenIds.isEmpty()) {
                throw new IllegalArgumentException(
                        "アレルゲンを1つ以上選択してください。");
            }

            // 99（アレルギーなし）が混ざっていないか確認
            if (allergenIds.contains(NO_ALLERGY_ID)) {
                throw new IllegalArgumentException(
                        "アレルゲンの選択内容が正しくありません。");
            }

            List<UserAllergen> saveList = new ArrayList<>();

            for (Integer allergenId : allergenIds) {

                AllergenMaster allergen = allergenMasterRepository
                        .findById(allergenId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "存在しないアレルゲンIDです。"));

                UserAllergen userAllergen = new UserAllergen();
                userAllergen.setUser(user);
                userAllergen.setAllergen(allergen);

                saveList.add(userAllergen);
            }

            userAllergenRepository.saveAll(saveList);

        // アレルギーなしの場合
        } else if ("no".equals(status)) {

            AllergenMaster noAllergy = allergenMasterRepository
                    .findById(NO_ALLERGY_ID)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "アレルギーなしのマスタが見つかりません。"));

            UserAllergen userAllergen = new UserAllergen();
            userAllergen.setUser(user);
            userAllergen.setAllergen(noAllergy);

            userAllergenRepository.save(userAllergen);

        // 未回答の場合
        } else if ("unanswered".equals(status)) {

            // 既存データ削除済みなので追加保存なし

        } else {
            throw new IllegalArgumentException(
                    "アレルギーの回答状態が正しくありません。");
        }
    }
}
