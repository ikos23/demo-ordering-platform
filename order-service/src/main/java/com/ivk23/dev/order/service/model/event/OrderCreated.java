package com.ivk23.dev.order.service.model.event;

import com.ivk23.dev.order.service.entity.Order;
import com.ivk23.dev.order.service.model.EventType;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

public class OrderCreated {

    private final String type = "Order";
    private final EventType eventType = EventType.ORDER_CREATED;

    private Long orderId;
    private Map<String, Object> orderData;

    public static OrderCreated from(Order order) {
        final var orderCreated = new OrderCreated();

        orderCreated.orderId = order.getId();

        final var typeRef = new TypeReference<Map<String, Object>>() {
        };
        orderCreated.orderData = new ObjectMapper().convertValue(order, typeRef);

        return orderCreated;
    }

    public String getType() {
        return type;
    }

    public EventType getEventType() {
        return eventType;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Map<String, Object> getOrderData() {
        return orderData;
    }
}
