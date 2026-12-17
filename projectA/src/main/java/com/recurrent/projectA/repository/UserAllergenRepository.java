package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.UserAllergen;

public interface UserAllergenRepository
<<<<<<< Updated upstream
		extends JpaRepository<UserAllergen, Integer> {
=======
        extends JpaRepository<UserAllergen, Integer> {
>>>>>>> Stashed changes

	List<UserAllergen> findByUser_UserId(Integer userId);

}