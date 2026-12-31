package com.financial.trading.backend.market;

import com.financial.trading.backend.service.MarketPriceService;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MarketDataScheduler {

    private final MarketDataProvider marketDataProvider;
    private final MarketPriceService marketPriceService;

    public MarketDataScheduler(
            MarketDataProvider marketDataProvider,
            MarketPriceService marketPriceService) {

        this.marketDataProvider = marketDataProvider;
        this.marketPriceService = marketPriceService;

        System.out.println("MarketDataScheduler initialized successfully");
    }

    @Scheduled(fixedRate = 2000)
    public void testScheduler() {
        System.out.println("TEST SCHEDULER RUNNING...");
    }
    @Scheduled(
            fixedRate = 2000,
            initialDelay = 1000
    )
    public void updateMarketPrices() {

        System.out.println("Market scheduler running...");

        try {
            marketDataProvider.getLatestPrices()
                    .forEach((symbol, price) -> {

                        System.out.println(
                                "Updating " + symbol + " : " + price);

                        marketPriceService.publishPrice(symbol, price);
                    });

        } catch (Exception exception) {
            System.err.println("Market scheduler error:");
            exception.printStackTrace();
        }
    }

    @PostConstruct
    public void init() {
        System.out.println("=================================");
        System.out.println("MARKET SCHEDULER BEAN INITIALIZED");
        System.out.println("=================================");
    }
}