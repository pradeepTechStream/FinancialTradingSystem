package com.financial.trading.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TradeResponse(
        Long id,
        String orderReference,
        String symbol,
        String orderType,
        Integer quantity,
        BigDecimal price,
        BigDecimal totalAmount,
        String status,
        LocalDateTime createdAt
) {}
