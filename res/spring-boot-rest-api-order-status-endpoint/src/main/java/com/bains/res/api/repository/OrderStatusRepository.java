package com.bains.res.api.repository;

import com.bains.res.api.model.OrderStatusEnum;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class OrderStatusRepository {

    private final Map<UUID, OrderStatusEnum> store = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // Sample data
        store.put(UUID.fromString("11111111-1111-1111-1111-111111111111"), OrderStatusEnum.CREATED);
        store.put(UUID.fromString("22222222-2222-2222-2222-222222222222"), OrderStatusEnum.CONFIRMED);
        store.put(UUID.fromString("33333333-3333-3333-3333-333333333333"), OrderStatusEnum.SHIPPED);
    }

    public Optional<OrderStatusEnum> findStatusById(UUID orderId) {
        return Optional.ofNullable(store.get(orderId));
    }
}
