package com.financial.trading.frontend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MarketPriceUpdate(
        String symbol,
        BigDecimal price,
        BigDecimal previousPrice,
        BigDecimal change,
        BigDecimal changePercent,
        LocalDateTime timestamp
) {}