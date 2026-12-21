package com.example.markettracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.markettracker.model.WatchlistItem;

public interface WatchlistRepository extends JpaRepository<WatchlistItem, String> {
}
