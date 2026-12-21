package com.example.markettracker.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.markettracker.client.MarketDataClient;
import com.example.markettracker.dto.ExternalQuoteResponse;
import com.example.markettracker.model.PriceSnapshot;
import com.example.markettracker.repository.PriceSnapshotRepository;

@Service
public class PriceService {

    private final MarketDataClient marketClient;
    private final PriceSnapshotRepository snapshotRepo;
    private final AlertService alertService;

    public PriceService(MarketDataClient marketClient,
                        PriceSnapshotRepository snapshot
