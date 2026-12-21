package com.recurrent.projectA.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.recurrent.projectA.entity.Delivery;
import com.recurrent.projectA.entity.Order;

public interface DeliveryRepository
		extends JpaRepository<Delivery, Integer> {

	// 注文に紐づく最新の配達情報を取得
	Optional<Delivery> findFirstByOrderOrderByDeliveryIdDesc(Order order);

	// 注文IDに紐づく配達を取得
	Delivery findByOrder_OrderId(Integer orderId);

	// 更新処理用：配達情報をロックして取得
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT d
			FROM Delivery d
			WHERE d.order.orderId = :orderId
			""")
	Optional<Delivery> findByOrderIdForUpdate(
			@Param("orderId") Integer orderId);
}