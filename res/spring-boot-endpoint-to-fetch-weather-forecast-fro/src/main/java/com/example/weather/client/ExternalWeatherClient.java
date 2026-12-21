package com.example.weather.client;

import com.example.weather.dto.WeatherForecastResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class ExternalWeatherClient {

    private static final Logger log = LoggerFactory.getLogger(ExternalWeatherClient.class);
    private final WebClient webClient;
    private final String apiKey;

    public ExternalWeatherClient(WebClient weatherWebClient,
                                 @Value("${provider.api-key}") String apiKey) {
        this.webClient = weatherWebClient;
        this.apiKey = apiKey;
    }

    @Retry(name = "weatherRetry")
    @CircuitBreaker(name = "weatherCircuitBreaker")
    public Mono<Map<String, Object>> fetchWeather(Map<String, String> queryParams) {
        // Ensure API key is added without logging it
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/data/2.5/forecast");
                    queryParams.forEach(uriBuilder::queryParam);
                    uriBuilder.queryParam("appid", apiKey);
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToMono(Map.class);
    }

    public WeatherForecastResponse mapToResponse(Map<String, Object> providerResponse, String location) {
        // providerResponse follows OpenWeatherMap forecast format
        // For simplicity, we map the first item in "list"
        var list = (java.util.List<Map<String, Object>>) providerResponse.get("list");
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("Empty forecast data");
        }
        Map<String, Object> firstDay = list.get(0);
        Map<String, Object> main = (Map<String, Object>) firstDay.get("main");
        java.util.List<Map<String, Object>> weatherArr = (java.util.List<Map<String, Object>>) firstDay.get("weather");
        Map<String, Object> weather = weatherArr != null && !weatherArr.isEmpty() ? weatherArr.get(0) : Map.of();

        WeatherForecastResponse resp = new WeatherForecastResponse();
        resp.setLocation(location);
        long dt = ((Number) firstDay.get("dt")).longValue();
        resp.setForecastDate(Instant.ofEpochSecond(dt).atOffset(ZoneOffset.UTC).toLocalDate());
        resp.setTemperature(((Number) main.get("temp")).doubleValue());
        resp.setHumidity(((Number) main.get("humidity")).intValue());
        resp.setWeatherDescription((String) weather.getOrDefault("description", "N/A"));
        Map<String, Object> wind = (Map<String, Object>) firstDay.get("wind");
        resp.setWindSpeed(((Number) wind.getOrDefault("speed", 0)).doubleValue());
        return resp;
    }
}
