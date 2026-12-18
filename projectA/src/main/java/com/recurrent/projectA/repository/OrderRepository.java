package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recurrent.projectA.entity.Order;
import com.recurrent.projectA.entity.User;

public interface OrderRepository
		extends JpaRepository<Order, Integer> {

	//ユーザーごとの注文履歴を新しい順に取得
	List<Order> findByUserOrderByOrderDateTimeDesc(User user);

	//ユーザーIDごとの注文履歴を新しい順に取得
	List<Order> findByUserUserIdOrderByOrderDateTimeDesc(Integer userId);

}
