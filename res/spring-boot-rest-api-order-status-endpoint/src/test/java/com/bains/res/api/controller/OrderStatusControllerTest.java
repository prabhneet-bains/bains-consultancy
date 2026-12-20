package com.bains.res.api.controller;

import com.bains.res.api.exception.OrderNotFoundException;
import com.bains.res.api.model.OrderStatusDto;
import com.bains.res.api.model.OrderStatusEnum;
import com.bains.res.api.service.OrderStatusService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = OrderStatusController.class)
class OrderStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderStatusService service;

    private static final String API_KEY = "test-api-key";

    @Test
    @DisplayName("Successful lookup returns 200")
    void testGetStatusSuccess() throws Exception {
        UUID id = UUID.randomUUID();
        OrderStatusDto dto = new OrderStatusDto(id.toString(), OrderStatusEnum.CREATED, Instant.now());

        Mockito.when(service.getOrderStatus(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/orders/{orderId}/status", id)
                        .header("X-API-KEY", API_KEY)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.orderId", is(id.toString())))
                .andExpect(jsonPath("$.status", is("CREATED")))
                .andExpect(jsonPath("$.lastUpdated", notNullValue()));
    }

    @Test
    @DisplayName("Unknown order returns 404")
    void testGetStatusNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(service.getOrderStatus(id)).thenThrow(new OrderNotFoundException("Not found"));

        mockMvc.perform(get("/api/v1/orders/{orderId}/status", id)
                        .header("X-API-KEY", API_KEY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    @DisplayName("Malformed UUID returns 400")
    void testGetStatusBadUuid() throws Exception {
        mockMvc.perform(get("/api/v1/orders/invalid-uuid/status")
                        .header("X-API-KEY", API_KEY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("Missing API key returns 401")
    void testMissingApiKey() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(get("/api/v1/orders/{orderId}/status", id))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    @DisplayName("Invalid API key returns 401")
    void testInvalidApiKey() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(get("/api/v1/orders/{orderId}/status", id)
                        .header("X-API-KEY", "wrong-key"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }
}
