package com.financial.trading.backend.repository;

import com.financial.trading.backend.entity.TradeOrderEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TradeRepository
        extends JpaRepository<TradeOrderEntity, Long> {

    boolean existsByOrderReference(String orderReference);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TradeOrderEntity t WHERE t.id = :id")
    Optional<TradeOrderEntity> findByIdForUpdate(@Param("id") Long id);

}
