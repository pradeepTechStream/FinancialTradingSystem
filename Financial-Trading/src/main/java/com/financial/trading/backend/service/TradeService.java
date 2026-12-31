package com.financial.trading.backend.service;


import com.financial.trading.backend.dto.TradeRequest;
import com.financial.trading.backend.dto.TradeResponse;
import com.financial.trading.backend.entity.TradeOrderEntity;
import com.financial.trading.backend.repository.TradeAuditRepository;
import com.financial.trading.backend.repository.TradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TradeService {

    private final TradeRepository repository;
    private final TradeAuditService tradeAuditService;



    public TradeService(TradeRepository repository,
                        TradeAuditService tradeAuditService) {
        this.repository = repository;
        this.tradeAuditService = tradeAuditService;
    }

    @Transactional
    public TradeResponse createTrade(TradeRequest request) {

        BigDecimal totalAmount = request.price()
                .multiply(BigDecimal.valueOf(request.quantity()));

        TradeOrderEntity trade = new TradeOrderEntity();

        trade.setOrderReference("TRD-" + UUID.randomUUID());

        trade.setSymbol(request.symbol().toUpperCase());
        trade.setOrderType(request.orderType().toUpperCase());
        trade.setQuantity(request.quantity());
        trade.setPrice(request.price());
        trade.setTotalAmount(totalAmount);
        trade.setStatus("NEW");

        TradeOrderEntity savedTrade = repository.save(trade);


        tradeAuditService.logEvent(
                savedTrade,
                "ORDER_CREATED",
                null,
                "NEW",

                "New " + savedTrade.getOrderType()
                        + " order created for "
                        + savedTrade.getSymbol()
        );


        return mapToResponse(savedTrade);
    }

    @Transactional(readOnly = true)
    public List<TradeResponse> getAllTrades() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TradeResponse getTradeById(Long id) {

        TradeOrderEntity trade = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Trade not found: " + id
                        )
                );

        return mapToResponse(trade);
    }

    private TradeResponse mapToResponse(
            TradeOrderEntity trade) {

        return new TradeResponse(
                trade.getId(),
                trade.getOrderReference(),
                trade.getSymbol(),
                trade.getOrderType(),
                trade.getQuantity(),
                trade.getPrice(),
                trade.getTotalAmount(),
                trade.getStatus(),
                trade.getCreatedAt()
        );
    }


    @Transactional
    public TradeResponse cancelTrade(Long tradeId) {

        // Lock the order to prevent concurrent execution/cancellation.
        TradeOrderEntity trade = repository.findByIdForUpdate(tradeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Trade order not found with ID: " + tradeId
                        )
                );

        // Only NEW orders can be cancelled.
        if (!"NEW".equalsIgnoreCase(trade.getStatus())) {
            throw new IllegalArgumentException(
                    "Only NEW orders can be cancelled. Current status: "
                            + trade.getStatus()
            );
        }

        String oldStatus = trade.getStatus();

        // Update order status.
        trade.setStatus("CANCELLED");

        TradeOrderEntity cancelledTrade = repository.save(trade);

        // Record cancellation in audit history.
        tradeAuditService.logEvent(
                cancelledTrade,
                "ORDER_CANCELLED",
                oldStatus,
                "CANCELLED",
                "Order cancelled successfully"
        );

        return mapToResponse(cancelledTrade);
    }


    @Transactional
    public TradeResponse modifyTrade(Long tradeId, TradeRequest request) {

        // Lock the existing order.
        TradeOrderEntity trade = repository.findByIdForUpdate(tradeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Trade order not found with ID: " + tradeId
                        )
                );

        // Only NEW orders can be modified.
        if (!"NEW".equalsIgnoreCase(trade.getStatus())) {
            throw new IllegalArgumentException(
                    "Only NEW orders can be modified. Current status: "
                            + trade.getStatus()
            );
        }

        // Capture old values for audit logging.
        String oldSymbol = trade.getSymbol();
        String oldOrderType = trade.getOrderType();
        Integer oldQuantity = trade.getQuantity();
        BigDecimal oldPrice = trade.getPrice();

        String oldStatus = trade.getStatus();

        // Calculate new total amount.
        BigDecimal newTotalAmount = request.price()
                .multiply(BigDecimal.valueOf(request.quantity()));

        // Update order details.
        trade.setSymbol(request.symbol().trim().toUpperCase());
        trade.setOrderType(request.orderType().trim().toUpperCase());
        trade.setQuantity(request.quantity());
        trade.setPrice(request.price());
        trade.setTotalAmount(newTotalAmount);

        TradeOrderEntity updatedTrade = repository.save(trade);

        // Record modification in audit history.
        String description =
                "Order modified. " +
                        "Old values: symbol=" + oldSymbol +
                        ", orderType=" + oldOrderType +
                        ", quantity=" + oldQuantity +
                        ", price=" + oldPrice +
                        ". New values: symbol=" + updatedTrade.getSymbol() +
                        ", orderType=" + updatedTrade.getOrderType() +
                        ", quantity=" + updatedTrade.getQuantity() +
                        ", price=" + updatedTrade.getPrice();

        tradeAuditService.logEvent(
                updatedTrade,
                "ORDER_MODIFIED",
                oldStatus,
                updatedTrade.getStatus(),

                description
        );

        return mapToResponse(updatedTrade);
    }


}
