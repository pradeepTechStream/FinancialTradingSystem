package com.financial.trading.backend.repository;

import com.financial.trading.backend.entity.TradeAuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeAuditRepository
        extends JpaRepository<TradeAuditEntity, Long> {

    List<TradeAuditEntity>
        findAllByOrderByEventTimeDesc();

    List<TradeAuditEntity>
        findByOrderIdOrderByEventTimeDesc(Long orderId);

    List<TradeAuditEntity>
        findBySymbolIgnoreCaseOrderByEventTimeDesc(String symbol);
}
