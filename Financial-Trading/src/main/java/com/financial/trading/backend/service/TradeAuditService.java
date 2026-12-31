package com.financial.trading.backend.service;

import com.financial.trading.backend.dto.AuditLogResponse;
import com.financial.trading.backend.entity.TradeAuditEntity;
import com.financial.trading.backend.entity.TradeOrderEntity;
import com.financial.trading.backend.repository.TradeAuditRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Service
public class TradeAuditService {

    private final TradeAuditRepository auditRepository;

    public TradeAuditService(TradeAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void logEvent(
            TradeOrderEntity trade,
            String action,
            String oldStatus,
            String newStatus,
            String performedBy,
            String description) {

        TradeAuditEntity audit = new TradeAuditEntity();

        audit.setOrderId(trade.getId());
        audit.setOrderReference(trade.getOrderReference());
        audit.setSymbol(trade.getSymbol());
        audit.setAction(action);
        audit.setOldStatus(oldStatus);
        audit.setNewStatus(newStatus);
        audit.setPerformedBy(performedBy);
        audit.setDescription(description);

        auditRepository.save(audit);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAllAuditLogs() {

        return auditRepository
                .findAllByOrderByEventTimeDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogsByOrderId(Long orderId) {

        return auditRepository
                .findByOrderIdOrderByEventTimeDesc(orderId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogsBySymbol(String symbol) {

        return auditRepository
                .findBySymbolIgnoreCaseOrderByEventTimeDesc(symbol)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private AuditLogResponse mapToResponse(TradeAuditEntity audit) {

        return new AuditLogResponse(
                audit.getId(),
                audit.getOrderId(),
                audit.getOrderReference(),
                audit.getSymbol(),
                audit.getAction(),
                audit.getOldStatus(),
                audit.getNewStatus(),
                audit.getPerformedBy(),
                audit.getDescription(),
                audit.getEventTime()
        );
    }

    private String getCurrentUsername() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return "SYSTEM";
        }

        return authentication.getName();
    }

    public void logEvent(
            TradeOrderEntity trade,
            String action,
            String oldStatus,
            String newStatus,
            String description) {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        String performedBy = "SYSTEM";

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            performedBy = authentication.getName();
        }

        logEvent(
                trade,
                action,
                oldStatus,
                newStatus,
                performedBy,
                description
        );
    }
}
