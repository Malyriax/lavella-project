package com.lavella.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lavella.entity.Order;
import com.lavella.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByOrderStatusOrderByCreatedAtAsc(OrderStatus orderStatus);

    List<Order> findByOrderStatusInOrderByCreatedAtAsc(List<OrderStatus> statuses);

    List<Order> findAllByOrderByCreatedAtDesc();

}
