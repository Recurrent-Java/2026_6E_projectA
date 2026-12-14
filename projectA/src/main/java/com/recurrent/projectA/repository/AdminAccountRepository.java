package com.recurrent.projectA.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.AdminAccount;

public interface AdminAccountRepository
        extends JpaRepository<AdminAccount, Integer> {

    Optional<AdminAccount> findByEmail(String email);

    boolean existsByEmail(String email);

}