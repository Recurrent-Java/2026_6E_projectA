package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.UserAllergen;

public interface UserAllergenRepository
		extends JpaRepository<UserAllergen, Integer> {

	// ユーザーIDからアレルギー情報を取得
	List<UserAllergen> findByUser_UserId(Integer userId);

	// ユーザーIDに紐づくアレルギー情報を削除
	void deleteByUser_UserId(Integer userId);

}