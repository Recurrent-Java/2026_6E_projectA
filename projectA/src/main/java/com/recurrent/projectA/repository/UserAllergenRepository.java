package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.UserAllergen;
import com.recurrent.projectA.entity.UserAllergenId;

public interface UserAllergenRepository
        extends JpaRepository<UserAllergen, UserAllergenId> {

    List<UserAllergen> findById_UserId(Integer userId);

}