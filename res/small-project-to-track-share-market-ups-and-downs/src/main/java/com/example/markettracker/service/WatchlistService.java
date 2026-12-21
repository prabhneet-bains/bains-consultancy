package com.example.markettracker.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.markettracker.client.MarketDataClient;
import com.example.markettracker.dto.ExternalQuoteResponse;
import com.example.markettracker.model.PriceSnapshot;
import com.example.markettracker.model.WatchlistItem;
import com.example.markettracker.repository.PriceSnapshotRepository;
import com.example.markettracker.repository.WatchlistRepository;

import jakarta.validation.ValidationException;

@Service
public class WatchlistService {

    private final WatchlistRepository watchlistRepo;
    private final MarketDataClient marketClient;
    private final PriceSnapshotRepository snapshotRepo;

    public WatchlistService(WatchlistRepository watchlistRepo,
                            MarketDataClient marketClient,
                            PriceSnapshotRepository snapshotRepo) {
        this.watchlistRepo = watchlistRepo;
        this.marketClient = marketClient;
        this.snapshotRepo = snapshotRepo;
    }

    @Transactional
    public WatchlistItem addSymbol(String symbol) {
        // Validate by fetching once
        ExternalQuoteResponse resp = marketClient.fetchQuote(symbol);
        if (resp == null || resp.getSymbol() == null) {
            throw new ValidationException("Invalid or unsupported symbol: " + symbol);
        }
        WatchlistItem item = new WatchlistItem();
        item.setSymbol(symbol);
        item.setAddedAt(LocalDateTime.now());
        return watchlistRepo.save(item);
    }

    @Transactional
    public void removeSymbol(String symbol) {
        watchlistRepo.deleteById(symbol);
    }

    @Transactional(readOnly = true)
    public List<WatchlistDto> listWatchlist() {
        List<WatchlistItem> items = watchlistRepo.findAll();
        return items.stream()
                .map(item -> {
                    PriceSnapshot latest = snapshotRepo.findTopBySymbolOrderByTimestampDesc(item.getSymbol());
                    double change = 0.0;
                    double percent = 0.0;
                    if (latest != null) {
                        PriceSnapshot previous = snapshotRepo.findTopBySymbolAndClosingTrueOrderByTimestampDesc(item.getSymbol());
                        if (previous != null && previous.getTimestamp().isBefore(latest.getTimestamp())) {
                            change = latest.getClose() - previous.getClose();
                            if (previous.getClose() != 0) {
                                percent = change / previous.getClose() * 100.0;
                            }
                        }
                    }
                    return new WatchlistDto(item.getSymbol(),
                                            latest != null ? latest.getClose() : null,
                                            change,
                                            percent);
                })
                .collect(Collectors.toList());
    }

    public static record WatchlistDto(String symbol,
                                      Double latestPrice,
                                      double absoluteChange,
                                      double percentChange) {}
}
