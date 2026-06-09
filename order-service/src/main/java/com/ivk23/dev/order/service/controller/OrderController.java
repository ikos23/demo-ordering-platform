package com.ivk23.dev.order.service.controller;

import com.ivk23.dev.order.service.entity.Order;
import com.ivk23.dev.order.service.exception.OrderNotFoundException;
import com.ivk23.dev.order.service.model.OrderStatus;
import com.ivk23.dev.order.service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/orders", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Orders", description = "Order management API")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(
            summary = "Get all orders",
            description = """
                    Returns a page of orders. Supports paging, sorting, and an optional status filter.
                    Use query parameters: `page`, `size`, `sort` (e.g. `sort=createdAt,desc`).
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of orders",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Page.class)))
    })
    public Page<Order> getAll(
            @Parameter(description = "Optional order status filter", in = ParameterIn.QUERY, example = "PENDING")
            @RequestParam(required = false) OrderStatus status,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return orderService.findAll(status, pageable);
    }

    @GetMapping("{id}")
    @Operation(
            summary = "Get order by ID",
            description = "Returns a single order."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Order.class))),
            @ApiResponse(responseCode = "404", description = "Order not found",
                    content = @Content)
    })
    public Order getById(
            @Parameter(description = "Order ID", example = "1", required = true)
            @PathVariable Long id) {

        final var order = orderService.findById(id);
        if (order == null) {
            throw new OrderNotFoundException(id);
        } else {
            return order;
        }

    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Create a new order",
            description = "Creates an order."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order created",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Order.class))),
            @ApiResponse(responseCode = "400", description = "Validation error (e.g. missing items)",
                    content = @Content)
    })
    public Order create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Order payload",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Order.class)))
            @RequestBody Order order) {
        return orderService.create(order);
    }
}
