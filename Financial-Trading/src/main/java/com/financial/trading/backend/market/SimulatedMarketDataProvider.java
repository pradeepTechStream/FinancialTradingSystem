
package com.financial.trading.backend.market;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class SimulatedMarketDataProvider implements MarketDataProvider {

    private final Map<String, BigDecimal> prices = new HashMap<>();

    public SimulatedMarketDataProvider() {

        prices.put("RELIANCE", new BigDecimal("1500.00"));
        prices.put("TCS", new BigDecimal("3500.00"));
        prices.put("INFY", new BigDecimal("1800.00"));
        prices.put("HDFCBANK", new BigDecimal("1700.00"));
        prices.put("ICICIBANK", new BigDecimal("1200.00"));

        System.out.println("Market Data Provider Initialized");
    }

    @Override
    public synchronized Map<String, BigDecimal> getLatestPrices() {

        Map<String, BigDecimal> updates = new HashMap<>();

        prices.forEach((symbol, oldPrice) -> {

            double movement = ThreadLocalRandom.current()
                    .nextDouble(-0.005, 0.005);

            double calculatedPrice = oldPrice.doubleValue() * (1 + movement);

            BigDecimal newPrice = BigDecimal.valueOf(
                    Math.round(calculatedPrice * 100) / 100.0
            );

            /*BigDecimal newPrice = oldPrice
                    .multiply(BigDecimal.valueOf(1 + movement))
                    .setScale(2, RoundingMode.HALF_UP);
*/
            prices.put(symbol, newPrice);

            updates.put(symbol, newPrice);
        });

        return updates;
    }
}
