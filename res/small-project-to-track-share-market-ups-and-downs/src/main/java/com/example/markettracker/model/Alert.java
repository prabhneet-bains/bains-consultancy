package com.example.markettracker.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String symbol;

    private double thresholdPercent; // e.g., 5.0 for 5%

    @Enumerated(EnumType.STRING)
    private Direction direction; // UP, DOWN, EITHER

    private boolean active = true;

    private LocalDate lastTriggered; // null if never triggered

    public enum Direction {
        UP, DOWN, EITHER
    }
}
