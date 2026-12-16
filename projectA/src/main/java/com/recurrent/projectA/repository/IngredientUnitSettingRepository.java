package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.IngredientUnitSetting;

public interface IngredientUnitSettingRepository
                extends JpaRepository<IngredientUnitSetting, Integer> {

}