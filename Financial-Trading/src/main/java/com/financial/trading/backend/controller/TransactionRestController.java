package com.financial.trading.backend.controller;

import com.financial.trading.backend.dto.TransactionResponse;
import com.financial.trading.backend.service.TransactionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionRestController {

    private final TransactionService transactionService;

    public TransactionRestController(
            TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {

        return ResponseEntity.ok(
                transactionService.getAllTransactions());
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<List<TransactionResponse>> getBySymbol(
            @PathVariable String symbol) {

        return ResponseEntity.ok(
                transactionService.getTransactionsBySymbol(symbol));
    }
}