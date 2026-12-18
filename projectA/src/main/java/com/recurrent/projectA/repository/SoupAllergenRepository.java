package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.recurrent.projectA.entity.SoupAllergen;

public interface SoupAllergenRepository extends JpaRepository<SoupAllergen, Integer> {

    List<SoupAllergen> findBySoup_SoupId(Integer soupId);

    void deleteBySoup_SoupId(Integer soupId);
    
    // アレルゲン検索
    @Query(value = "SELECT allergen_id FROM soup_allergens WHERE soup_id = :soupId", nativeQuery = true)
    List<Integer> findAllergenIdsBySoupId(@Param("soupId") Integer soupId);
}