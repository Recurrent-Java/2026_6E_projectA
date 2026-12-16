package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Soup;

public interface SoupRepository
                extends JpaRepository<Soup, Integer> {

}