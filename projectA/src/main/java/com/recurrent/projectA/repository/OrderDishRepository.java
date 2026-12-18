package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Order;
import com.recurrent.projectA.entity.OrderDish;

public interface OrderDishRepository
        extends JpaRepository<OrderDish, Integer> {

    // 注文ごとの料理一覧を取得
    List<OrderDish> findByOrderOrderByOrderDishIdAsc(Order order);

	List<OrderDish> findByOrder_OrderId(Integer orderId);
}