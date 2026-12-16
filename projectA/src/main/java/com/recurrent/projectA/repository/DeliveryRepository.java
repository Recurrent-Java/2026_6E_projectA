package com.recurrent.projectA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Delivery;

public interface DeliveryRepository
                extends JpaRepository<Delivery, Integer> {

}