package com.example.weather.service;

import com.example.weather.client.ExternalWeatherClient;
import com.example.weather.dto.WeatherForecastResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.HashMap;
import java.util.Map;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);
    private final ExternalWeatherClient externalClient;

    public WeatherService(ExternalWeatherClient externalClient) {
        this.externalClient = externalClient;
    }

    @Cacheable(value = "weatherCache", key = "#root.methodName + ':' + #city + ':' + #lat + ':' + #lon + ':' + #days + ':' + #units")
    public Mono<WeatherForecastResponse> getForecast(String city,
                                                     Double lat,
                                                     Double lon,
                                                     int days,
                                                     String units) {
        Map<String, String> query = new HashMap<>();
        if (city != null) {
            query.put("q", city);
        } else {
            query.put("lat", lat.toString());
            query.put("lon", lon.toString());
        }
        query.put("cnt", String.valueOf(days));
        query.put("units", units);
        String locationKey = city != null ? city : lat + "," + lon;

        long start = System.currentTimeMillis();
        return externalClient.fetchWeather(query)
                .map(providerMap -> externalClient.mapToResponse(providerMap, locationKey))
                .doOnSuccess(r -> log.info("Weather fetch success for {} in {} ms", locationKey, System.currentTimeMillis() - start))
                .doOnError(e -> log.warn("Weather fetch failed for {} after {} ms: {}", locationKey, System.currentTimeMillis() - start, e.getMessage()));
    }
}
