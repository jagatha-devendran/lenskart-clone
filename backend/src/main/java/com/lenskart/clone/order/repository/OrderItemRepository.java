package com.lenskart.clone.order.repository;

import com.lenskart.clone.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderIdInOrderByIdAsc(Collection<Long> orderIds);
}
