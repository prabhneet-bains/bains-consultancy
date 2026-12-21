package com.example.weather.dto;

import java.time.Instant;

public class ErrorResponse {
    private String code;
    private String message;
    private Instant timestamp;
    private String correlationId;

    public ErrorResponse() {}

    public ErrorResponse(String code, String message, String correlationId) {
        this.code = code;
        this.message = message;
        this.timestamp = Instant.now();
        this.correlationId = correlationId;
    }

    // Getters and setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}
