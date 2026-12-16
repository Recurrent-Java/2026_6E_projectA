package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.SoupAllergen;

public interface SoupAllergenRepository
        extends JpaRepository<SoupAllergen, Integer> {

}