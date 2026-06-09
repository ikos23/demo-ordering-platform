package com.ivk23.dev.order.service.repository;

import com.ivk23.dev.order.service.entity.Order;
import com.ivk23.dev.order.service.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Order findById(long id);

    Page<Order> findAllBy(Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
