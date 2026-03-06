package com.example.order.repository;

import com.example.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    // Find all orders for a product
    List<Order> findByProductId(String productId);

    // Find orders by status (CREATED, FAILED, etc.)
    List<Order> findByStatus(String status);
}

