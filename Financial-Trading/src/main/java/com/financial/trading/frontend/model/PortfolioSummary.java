package com.financial.trading.frontend.model;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioSummary(
        BigDecimal totalInvestment,
        BigDecimal currentValue,
        BigDecimal realizedPnl,
        BigDecimal unrealizedPnl,
        BigDecimal totalPnl,
        List<Holding> holdings
) {}
