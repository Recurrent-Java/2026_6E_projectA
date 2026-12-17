package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.OrderStatusMaster;

public interface OrderStatusMasterRepository extends JpaRepository<OrderStatusMaster, Integer> {

}
