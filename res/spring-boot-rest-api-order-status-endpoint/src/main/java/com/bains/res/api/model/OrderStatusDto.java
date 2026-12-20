package com.bains.res.api.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public class OrderStatusDto {

    private String orderId;
    private OrderStatusEnum status;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant lastUpdated;

    public OrderStatusDto() {
    }

    public OrderStatusDto(String orderId, OrderStatusEnum status, Instant lastUpdated) {
        this.orderId = orderId;
        this.status = status;
        this.lastUpdated = lastUpdated;
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderStatusEnum getStatus() {
        return status;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setStatus(OrderStatusEnum status) {
        this.status = status;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
