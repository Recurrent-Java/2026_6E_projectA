package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.AllergenMaster;

public interface AllergenMasterRepository extends JpaRepository<AllergenMaster, Integer> {

	// 指定されたアレルゲンIDを除外し、IDの昇順で取得
	List<AllergenMaster> findByAllergenIdNotOrderByAllergenIdAsc(
			Integer allergenId);
}