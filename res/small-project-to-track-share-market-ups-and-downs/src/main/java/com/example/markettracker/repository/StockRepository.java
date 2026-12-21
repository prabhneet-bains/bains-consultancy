package com.example.markettracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.markettracker.model.Stock;

public interface StockRepository extends JpaRepository<Stock, String> {
}
