package com.financial.trading.backend.dto;

import java.math.BigDecimal;

public record HoldingResponse(
        String symbol,
        Integer quantity,
        BigDecimal averagePrice,
        BigDecimal marketPrice,
        BigDecimal investmentValue,
        BigDecimal currentValue,
        BigDecimal realizedPnl,
        BigDecimal unrealizedPnl
) {}
