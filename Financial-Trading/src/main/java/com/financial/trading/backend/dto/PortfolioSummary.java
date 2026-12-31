package com.financial.trading.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioSummary(
        BigDecimal totalInvestment,
        BigDecimal currentValue,
        BigDecimal realizedPnl,
        BigDecimal unrealizedPnl,
        BigDecimal totalPnl,
        List<HoldingResponse> holdings
) {}
