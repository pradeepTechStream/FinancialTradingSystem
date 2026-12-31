package com.financial.trading.frontend.model;

import java.math.BigDecimal;

public record Holding(
        String symbol,
        Integer quantity,
        BigDecimal averagePrice,
        BigDecimal marketPrice,
        BigDecimal investmentValue,
        BigDecimal currentValue,
        BigDecimal realizedPnl,
        BigDecimal unrealizedPnl
) {}
