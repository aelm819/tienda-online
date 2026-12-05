package com.iescelia.tienda_online.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iescelia.tienda_online.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    boolean existsByProductId(Long productId);
}
