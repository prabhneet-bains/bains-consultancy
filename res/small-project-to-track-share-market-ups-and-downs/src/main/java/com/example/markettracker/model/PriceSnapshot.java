package com.example.markettracker.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(indexes = {@Index(columnList = "symbol, timestamp")})
public class PriceSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String symbol;

    private LocalDateTime timestamp;

    private double open;
    private double high;
    private double low;
    private double close;
    private long volume;

    private boolean closing; // true if this snapshot is the daily closing price
}
