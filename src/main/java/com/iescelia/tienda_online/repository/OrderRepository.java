package com.iescelia.tienda_online.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Order> findAllByOrderByCreatedAtDesc();
}
