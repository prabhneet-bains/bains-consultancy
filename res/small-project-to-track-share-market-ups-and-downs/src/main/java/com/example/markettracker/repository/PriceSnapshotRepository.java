package com.example.markettracker.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.markettracker.model.PriceSnapshot;

public interface PriceSnapshotRepository extends JpaRepository<PriceSnapshot, Long> {

    PriceSnapshot findTopBySymbolOrderByTimestampDesc(String symbol);

    List<PriceSnapshot> findBySymbolAndTimestampBetweenOrderByTimestampAsc(String symbol,
                                                                          LocalDateTime from,
                                                                          LocalDateTime to);

    PriceSnapshot findTopBySymbolAndClosingTrueOrderByTimestampDesc(String symbol);

    PriceSnapshot findTopBySymbolAndTimestampBetweenAndClosingTrueOrderByTimestampDesc(String symbol,
                                                                                     LocalDateTime from,
                                                                                     LocalDateTime to);
}
