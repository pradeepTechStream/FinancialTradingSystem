package com.financial.trading.backend.controller;

import com.financial.trading.backend.market.MarketDataProvider;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/market")
public class MarketDataRestController {

    private final MarketDataProvider marketDataProvider;

    public MarketDataRestController(
            MarketDataProvider marketDataProvider) {
        this.marketDataProvider = marketDataProvider;
    }

    @GetMapping("/prices")
    public Map<String, java.math.BigDecimal> getMarketPrices() {
        return marketDataProvider.getLatestPrices();
    }
}