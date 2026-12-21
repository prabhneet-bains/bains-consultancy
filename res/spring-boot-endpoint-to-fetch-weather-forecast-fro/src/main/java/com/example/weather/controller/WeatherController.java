package com.example.weather.controller;

import com.example.weather.dto.ErrorResponse;
import com.example.weather.dto.WeatherForecastResponse;
import com.example.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/weather")
@Validated
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @Operation(summary = "Get weather forecast")
    @GetMapping("/forecast")
    public Mono<ResponseEntity<?>> getForecast(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestParam(defaultValue = "3") @Min(1) @Max(7) int days,
            @RequestParam(defaultValue = "metric") @Pattern(regexp = "metric|imperial") String units) {

        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);

        // Validation of mutually exclusive parameters
        boolean hasCity = city != null && !city.isBlank();
        boolean hasCoords = lat != null && lon != null;
        if (hasCity == hasCoords) { // both true or both false
            ErrorResponse err = new ErrorResponse("INVALID_PARAMS",
                    "Provide either city or both lat and lon, but not both.", correlationId);
            MDC.clear();
            return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err));
        }

        return weatherService.getForecast(city, lat, lon, days, units)
                .map(resp -> {
                    MDC.clear();
                    return ResponseEntity.ok(resp);
                })
                .onErrorResume(e -> {
                    ErrorResponse err;
                    HttpStatus status;
                    if (e instanceof org.springframework.web.reactive.function.client.WebClientResponseException.NotFound) {
                        status = HttpStatus.NOT_FOUND;
                        err = new ErrorResponse("NOT_FOUND", "Location not found", correlationId);
