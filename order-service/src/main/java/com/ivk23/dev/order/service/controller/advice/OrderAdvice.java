package com.ivk23.dev.order.service.controller.advice;

import com.ivk23.dev.order.service.controller.OrderController;
import com.ivk23.dev.order.service.exception.OrderItemsMissingException;
import com.ivk23.dev.order.service.exception.OrderNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = OrderController.class)
public class OrderAdvice {

    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String orderNotFoundHandler(OrderNotFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(OrderItemsMissingException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String orderItemsMissingHandler(OrderItemsMissingException ex) {
        return ex.getMessage();
    }

}
