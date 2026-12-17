package com.recurrent.projectA.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Delivery;
import com.recurrent.projectA.entity.Order;

public interface DeliveryRepository
        extends JpaRepository<Delivery, Integer> {

    // 注文に紐づく最新の配達情報を取得
    Optional<Delivery> findFirstByOrderOrderByDeliveryIdDesc(Order order);
    
    // 注文IDに紐づく配達を取得
    Delivery findByOrder_OrderId(Integer orderId);

}