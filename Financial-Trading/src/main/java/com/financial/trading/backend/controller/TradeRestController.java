package com.financial.trading.backend.controller;


import com.financial.trading.backend.dto.TradeRequest;
import com.financial.trading.backend.dto.TradeResponse;
import com.financial.trading.backend.service.TradeService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeRestController {
    private final TradeService tradeService;

    public TradeRestController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TradeResponse createTrade(@Valid @RequestBody TradeRequest request) {
        return tradeService.createTrade(request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    @GetMapping
    public List<TradeResponse> getAllTrades() {
        return tradeService.getAllTrades();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    @GetMapping("/{id}")
    public TradeResponse getTradeById(@PathVariable Long id) {
        return tradeService.getTradeById(id);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<TradeResponse> cancelTrade(@PathVariable Long id) {
        TradeResponse response = tradeService.cancelTrade(id);
        return ResponseEntity.ok(response);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<TradeResponse> modifyTrade(@PathVariable Long id,@Valid @RequestBody TradeRequest request) {
        TradeResponse response =tradeService.modifyTrade(id, request);
        return ResponseEntity.ok(response);
    }


}
