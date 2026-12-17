package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.UserAllergen;

public interface UserAllergenRepository
        extends JpaRepository<UserAllergen, Integer> {

    List<UserAllergen> findByUser_UserId(Integer userId);

}