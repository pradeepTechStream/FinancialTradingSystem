package com.financial.trading.backend.repository;

import com.financial.trading.backend.entity.TradeTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeTransactionRepository
        extends JpaRepository<TradeTransactionEntity, Long> {

    List<TradeTransactionEntity>
        findAllByOrderByExecutedAtDesc();

    List<TradeTransactionEntity>
        findBySymbolIgnoreCaseOrderByExecutedAtDesc(String symbol);
}