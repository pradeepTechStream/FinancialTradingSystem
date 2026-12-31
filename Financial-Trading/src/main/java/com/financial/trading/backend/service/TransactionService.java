package com.financial.trading.backend.service;

import com.financial.trading.backend.dto.TransactionResponse;
import com.financial.trading.backend.entity.TradeTransactionEntity;
import com.financial.trading.backend.repository.TradeTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {

    private final TradeTransactionRepository repository;

    public TransactionService(TradeTransactionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {

        return repository.findAllByOrderByExecutedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsBySymbol(
            String symbol) {

        return repository
                .findBySymbolIgnoreCaseOrderByExecutedAtDesc(symbol)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private TransactionResponse mapToResponse(
            TradeTransactionEntity transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getTradeOrder().getId(),
                transaction.getTradeOrder().getOrderReference(),
                transaction.getSymbol(),
                transaction.getOrderType(),
                transaction.getQuantity(),
                transaction.getExecutionPrice(),
                transaction.getTotalAmount(),
                transaction.getExecutedAt()
        );
    }
}