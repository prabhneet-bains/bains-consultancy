package com.example.markettracker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.markettracker.model.Alert;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findBySymbolAndActiveTrue(String symbol);
}
