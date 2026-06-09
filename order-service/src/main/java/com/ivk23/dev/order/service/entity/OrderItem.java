package com.ivk23.dev.order.service.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
@Schema(description = "Single line item belonging to an order")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Schema(description = "Auto-generated item ID", example = "10", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    @Schema(hidden = true)
    private Order order;

    @Column(name = "name", nullable = false, length = 255)
    @Schema(description = "Product or item name", example = "iPhone 14 Pro Max",
            requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255)
    private String name;

    @Column(name = "quantity", nullable = false)
    @Schema(description = "Quantity ordered", example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1")
    private int quantity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
