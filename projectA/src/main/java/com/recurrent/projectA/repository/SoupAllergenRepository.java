package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.SoupAllergen;

public interface SoupAllergenRepository extends JpaRepository<SoupAllergen, Integer> {

    List<SoupAllergen> findBySoup_SoupId(Integer soupId);

    void deleteBySoup_SoupId(Integer soupId);
}