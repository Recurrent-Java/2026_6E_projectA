package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.SoupAllergen;

public interface SoupAllergenRepository
		extends JpaRepository<SoupAllergen, Integer> {

 // スープIDから紐づくアレルゲンを取得
    List<SoupAllergen> findBySoup_SoupId(Integer soupId);
}