package com.example.markettracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.example.markettracker.config.MarketApiConfig;

@SpringBootApplication
@EnableConfigurationProperties(MarketApiConfig.class)
public class MarketTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarketTrackerApplication.class, args);
    }
}
