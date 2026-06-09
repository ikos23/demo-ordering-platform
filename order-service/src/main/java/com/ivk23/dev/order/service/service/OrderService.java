package com.ivk23.dev.order.service.service;

import com.ivk23.dev.order.service.entity.Order;
import com.ivk23.dev.order.service.entity.Outbox;
import com.ivk23.dev.order.service.exception.OrderItemsMissingException;
import com.ivk23.dev.order.service.model.OrderStatus;
import com.ivk23.dev.order.service.model.event.OrderCreated;
import com.ivk23.dev.order.service.repository.OrderRepository;
import com.ivk23.dev.order.service.repository.OutboxRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;

    public OrderService(OrderRepository orderRepository, OutboxRepository outboxRepository) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
    }

    public Order findById(long id) {
        return orderRepository.findById(id);
    }

    public Page<Order> findAll(OrderStatus status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findByStatus(status, pageable);
        }
        return orderRepository.findAllBy(pageable);
    }

    @Transactional
    public Order create(Order order) {
        if (order.getItems() != null && !order.getItems().isEmpty()) {

            // first we persist the actual order
            final var savedOrder = save(order);

            // then event data
            outboxRepository.save(createOutbox(savedOrder));

            return savedOrder;
        } else {
            throw new OrderItemsMissingException();
        }
    }

    private Order save(Order order) {
        order.getItems().forEach(item -> {
            item.setId(null);
            item.setOrder(order);
        });
        order.setId(null);

        return orderRepository.save(order);
    }

    private Outbox createOutbox(Order order) {
        final var outbox = new Outbox();
        final var orderEvent = OrderCreated.from(order);

        outbox.setEventId(UUID.randomUUID());
        outbox.setAggregateType(orderEvent.getType());
        outbox.setAggregateId(orderEvent.getOrderId().toString());
        outbox.setEventType(orderEvent.getEventType());
        outbox.setPayload(orderEvent.getOrderData());
        outbox.setHeaders(Map.of());

        return outbox;
    }

}
