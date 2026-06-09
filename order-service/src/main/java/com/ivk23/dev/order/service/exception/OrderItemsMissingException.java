package com.ivk23.dev.order.service.exception;

public class OrderItemsMissingException extends RuntimeException {

    public OrderItemsMissingException() {
        super("Order items are missing. Order must always have at least one item.");
    }

}
