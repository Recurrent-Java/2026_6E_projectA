package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.PaymentMethodMaster;

public interface PaymentMethodMasterRepository extends JpaRepository<PaymentMethodMaster, Integer> {

}
