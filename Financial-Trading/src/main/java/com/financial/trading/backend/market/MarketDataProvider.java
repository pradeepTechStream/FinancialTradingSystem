package com.financial.trading.backend.market;

import java.math.BigDecimal;
import java.util.Map;

public interface MarketDataProvider {

    Map<String, BigDecimal> getLatestPrices();
}