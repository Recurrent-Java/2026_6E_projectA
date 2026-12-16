package com.recurrent.projectA.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Administrator;

public interface AdministratorRepository
        extends JpaRepository<Administrator, Integer> {

    Optional<Administrator> findByEmail(String email);

    boolean existsByEmail(String email);

}