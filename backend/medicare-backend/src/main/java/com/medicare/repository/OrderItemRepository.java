package com.medicare.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.medicare.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findAllByOrderId(Long orderId);
}
