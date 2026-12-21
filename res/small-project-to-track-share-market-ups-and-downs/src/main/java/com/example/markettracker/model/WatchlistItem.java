package com.example.markettracker.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class WatchlistItem {

    @Id
    private String symbol;

    private LocalDateTime addedAt;
}
