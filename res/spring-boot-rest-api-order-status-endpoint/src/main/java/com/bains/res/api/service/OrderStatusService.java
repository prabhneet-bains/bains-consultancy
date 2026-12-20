package com.bains.res.api.service;

import com.bains.res.api.exception.OrderNotFoundException;
import com.bains.res.api.model.OrderStatusDto;
import com.bains.res.api.model.OrderStatusEnum;
import com.bains.res.api.repository.OrderStatusRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class OrderStatusService {

    private final OrderStatusRepository repository;

    public OrderStatusService(OrderStatusRepository repository) {
        this.repository = repository;
    }

    public OrderStatusDto getOrderStatus(UUID orderId) {
        OrderStatusEnum status = repository.findStatusById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        return new OrderStatusDto(orderId.toString(), status, Instant.now());
    }
}
