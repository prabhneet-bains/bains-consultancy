package com.bains.res.api.controller;

import com.bains.res.api.exception.OrderNotFoundException;
import com.bains.res.api.model.OrderStatusDto;
import com.bains.res.api.service.OrderStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderStatusController {

    private final OrderStatusService service;

    public OrderStatusController(OrderStatusService service) {
        this.service = service;
    }

    @Operation(summary = "Get current status of an order",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Order status retrieved"),
                    @ApiResponse(responseCode = "400", description = "Invalid orderId format"),
                    @ApiResponse(responseCode = "401", description = "Missing/invalid API key"),
                    @ApiResponse(responseCode = "404", description = "Order not found")
            })
    @GetMapping(value = "/{orderId}/status", produces = MediaType.APPLICATION_JSON_VALUE)
    public OrderStatusDto getOrderStatus(@PathVariable @NotBlank String orderId) {
        UUID uuid;
        try {
            uuid = UUID.fromString(orderId);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid UUID format for orderId");
        }
        return service.getOrderStatus(uuid);
    }
}
