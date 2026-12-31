package com.financial.trading.frontend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TradeOrder {

    private Long id;
    private String orderReference;
    private String symbol;
    private String orderType;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;

    public TradeOrder() {
    }

    public TradeOrder(String symbol,
                      String orderType,
                      Integer quantity,
                      BigDecimal price) {

        this.symbol = symbol;
        this.orderType = orderType;
        this.quantity = quantity;
        this.price = price;

        this.totalAmount =
                price.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public String getOrderReference() {
        return orderReference;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getOrderType() {
        return orderType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setOrderReference(String orderReference) {
        this.orderReference = orderReference;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
