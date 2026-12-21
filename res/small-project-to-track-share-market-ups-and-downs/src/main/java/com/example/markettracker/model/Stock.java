package com.example.markettracker.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Stock {
    @Id
    private String symbol;
    private String name;
    private String exchange;
    private String currency;
}
