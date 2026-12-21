package com.example.markettracker.client;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.markettracker.config.MarketApiConfig;
import com.example.markettracker.dto.ExternalQuoteResponse;

import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Component
public class MarketDataClient {

    private final WebClient webClient;
    private final MarketApiConfig config;

    public MarketDataClient(MarketApiConfig config) {
        this.config = config;
        this.webClient = WebClient.builder()
                .baseUrl(config.getBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .defaultHeader("X-API-KEY", config.getApiKey())
                .build();
    }

    public ExternalQuoteResponse fetchQuote(String symbol) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("symbol", symbol)
                        .build())
                .retrieve()
                .bodyToMono(ExternalQuoteResponse.class)
                .timeout(Duration.ofMillis(config.getTimeoutMs()))
                .retryWhen(Retry.max(1).filter(throwable -> true))
                .onErrorMap(throwable -> new RuntimeException("External provider error", throwable))
                .block();
    }
}
