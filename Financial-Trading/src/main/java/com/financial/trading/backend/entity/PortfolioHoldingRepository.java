package com.financial.trading.backend.entity;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PortfolioHoldingRepository
        extends JpaRepository<PortfolioHoldingEntity, Long> {

    Optional<PortfolioHoldingEntity> findBySymbol(String symbol);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM PortfolioHoldingEntity h WHERE h.symbol = :symbol")
    Optional<PortfolioHoldingEntity> findBySymbolForUpdate(
            @Param("symbol") String symbol);

    List<PortfolioHoldingEntity> findAllByQuantityGreaterThan(int quantity);
}
