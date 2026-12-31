package com.financial.trading.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financial.trading.backend.config.MarketWebSocketHandler;
import com.financial.trading.backend.dto.MarketPriceUpdate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MarketPriceService {

    private final PortfolioService portfolioService;
    private final MarketWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;

    private final Map<String, BigDecimal> previousPrices =
            new ConcurrentHashMap<>();

    public MarketPriceService(
            PortfolioService portfolioService,
            MarketWebSocketHandler webSocketHandler,
            ObjectMapper objectMapper) {

        this.portfolioService = portfolioService;
        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void publishPrice(String symbol, BigDecimal price) {

        BigDecimal previous = previousPrices.getOrDefault(symbol, price);

        // Reuse the existing portfolio market-price update logic.
        portfolioService.updateMarketPrice(symbol, price);

        BigDecimal change = price.subtract(previous);

        BigDecimal changePercent = previous.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : change.multiply(BigDecimal.valueOf(100))
                        .divide(previous, 2);

        MarketPriceUpdate update = new MarketPriceUpdate(
                symbol,
                price,
                previous,
                change,
                changePercent,
                LocalDateTime.now()
        );

        previousPrices.put(symbol, price);

        try {
            webSocketHandler.broadcast(
                    objectMapper.writeValueAsString(update));

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to serialize market price update", exception);
        }
    }
}