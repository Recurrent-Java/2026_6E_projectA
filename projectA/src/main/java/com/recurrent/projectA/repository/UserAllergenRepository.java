package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.recurrent.projectA.entity.UserAllergen;

public interface UserAllergenRepository
		extends JpaRepository<UserAllergen, Integer> {

<<<<<<< Updated upstream
	// ユーザーIDからアレルギー情報を取得
	List<UserAllergen> findByUser_UserId(Integer userId);

	// ユーザーIDに紐づくアレルギー情報を削除
	void deleteByUser_UserId(Integer userId);
=======
    List<UserAllergen> findByUser_UserId(Integer userId);
    
    @Query(value = "SELECT allergen_id FROM user_allergens WHERE user_id = :userId", nativeQuery = true)
    List<Integer> findAllergenIdsByUserId(@Param("userId") Integer userId);
>>>>>>> Stashed changes

}