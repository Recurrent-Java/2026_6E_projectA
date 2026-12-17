package com.recurrent.projectA.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.OrderNumberSequence;

public interface OrderNumberSequenceRepository
		extends JpaRepository<OrderNumberSequence, LocalDate> {

}