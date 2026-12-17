package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.DeliveryStatusMaster;

public interface DeliveryStatusMasterRepository extends JpaRepository<DeliveryStatusMaster, Integer> {

}
