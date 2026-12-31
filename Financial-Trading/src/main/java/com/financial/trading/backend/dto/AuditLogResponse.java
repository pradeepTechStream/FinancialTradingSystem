package com.financial.trading.backend.dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        Long orderId,
        String orderReference,
        String symbol,
        String action,
        String oldStatus,
        String newStatus,
        String performedBy,
        String description,
        LocalDateTime eventTime
) {}