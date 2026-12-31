package com.financial.trading.backend.controller;

import com.financial.trading.backend.dto.AuditLogResponse;
import com.financial.trading.backend.service.TradeAuditService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
@EnableMethodSecurity
public class AuditRestController {

    private final TradeAuditService auditService;

    public AuditRestController(TradeAuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLogResponse>> getAllLogs() {

        return ResponseEntity.ok(
                auditService.getAllAuditLogs());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<AuditLogResponse>> getByOrderId(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                auditService.getAuditLogsByOrderId(orderId));
    }

    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<List<AuditLogResponse>> getBySymbol(
            @PathVariable String symbol) {

        return ResponseEntity.ok(
                auditService.getAuditLogsBySymbol(symbol));
    }
}
