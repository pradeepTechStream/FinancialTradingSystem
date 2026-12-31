package com.financial.trading.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long transactionId,
        Long orderId,
        String orderReference,
        String symbol,
        String orderType,
        Integer quantity,
        BigDecimal executionPrice,
        BigDecimal totalAmount,
        LocalDateTime executedAt
) {}