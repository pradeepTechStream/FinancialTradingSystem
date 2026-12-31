package com.financial.trading.backend.controller;

import com.financial.trading.backend.dto.HoldingResponse;
import com.financial.trading.backend.dto.PortfolioSummary;
import com.financial.trading.backend.dto.TradeResponse;
import com.financial.trading.backend.service.PortfolioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PortfolioRestController {

    private final PortfolioService portfolioService;

    public PortfolioRestController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/trades/{id}/execute")
    public ResponseEntity<TradeResponse> executeTrade(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                portfolioService.executeTrade(id));
    }

    @GetMapping("/portfolio")
    public ResponseEntity<PortfolioSummary> getPortfolio() {
        return ResponseEntity.ok(
                portfolioService.getPortfolio());
    }

    @PutMapping("/portfolio/{symbol}/market-price")
    public ResponseEntity<HoldingResponse> updateMarketPrice(
            @PathVariable String symbol,
            @RequestBody Map<String, BigDecimal> request) {

        return ResponseEntity.ok(
                portfolioService.updateMarketPrice(
                        symbol, request.get("marketPrice")));
    }
}
