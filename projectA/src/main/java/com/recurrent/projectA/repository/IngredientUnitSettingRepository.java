package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.IngredientUnitSetting;

public interface IngredientUnitSettingRepository
		extends JpaRepository<IngredientUnitSetting, Integer> {

	// 食材基本単位設定を1件取得
	IngredientUnitSetting findFirstByOrderBySettingIdAsc();
}