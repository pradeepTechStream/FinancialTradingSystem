package com.financial.trading.frontend.model;

import java.time.LocalDateTime;

public class AuditLog {

    private Long id;
    private Long orderId;
    private String orderReference;
    private String symbol;
    private String action;
    private String oldStatus;
    private String newStatus;
    private String performedBy;
    private String description;
    private LocalDateTime eventTime;

    public AuditLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderReference() { return orderReference; }
    public void setOrderReference(String value) {
        this.orderReference = value;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }
}