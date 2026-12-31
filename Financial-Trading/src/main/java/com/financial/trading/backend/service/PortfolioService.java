package com.financial.trading.backend.service;

import com.financial.trading.backend.dto.HoldingResponse;
import com.financial.trading.backend.dto.PortfolioSummary;
import com.financial.trading.backend.dto.TradeResponse;
import com.financial.trading.backend.entity.PortfolioHoldingEntity;
import com.financial.trading.backend.entity.PortfolioHoldingRepository;
import com.financial.trading.backend.entity.TradeOrderEntity;
import com.financial.trading.backend.entity.TradeTransactionEntity;
import com.financial.trading.backend.repository.TradeRepository;
import com.financial.trading.backend.repository.TradeTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PortfolioService {

    private final PortfolioHoldingRepository holdingRepository;
    private final TradeRepository tradeRepository;

    private final TradeTransactionRepository transactionRepository;

    private final TradeAuditService tradeAuditService;

    public PortfolioService(
            PortfolioHoldingRepository holdingRepository,
            TradeRepository tradeRepository,
            TradeTransactionRepository transactionRepository,
            TradeAuditService tradeAuditService) {
        this.holdingRepository = holdingRepository;
        this.tradeRepository = tradeRepository;
        this.transactionRepository = transactionRepository;
        this.tradeAuditService = tradeAuditService;
    }

    @Transactional
    public TradeResponse executeTrade(Long tradeId) {

        TradeOrderEntity trade = tradeRepository
                .findByIdForUpdate(tradeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Trade not found"));

        if (!"NEW".equalsIgnoreCase(trade.getStatus())) {
            throw new IllegalArgumentException(
                    "Only NEW orders can be executed");
        }

        String symbol = trade.getSymbol().toUpperCase();
        String orderType = trade.getOrderType().toUpperCase();

        PortfolioHoldingEntity holding = holdingRepository
                .findBySymbolForUpdate(symbol)
                .orElseGet(() -> {
                    PortfolioHoldingEntity newHolding =
                            new PortfolioHoldingEntity();
                    newHolding.setSymbol(symbol);
                    return newHolding;
                });

        int orderQuantity = trade.getQuantity();
        BigDecimal orderPrice = trade.getPrice();

        if ("BUY".equals(orderType)) {
            executeBuy(holding, orderQuantity, orderPrice);
        } else if ("SELL".equals(orderType)) {
            executeSell(holding, orderQuantity, orderPrice);
        } else {
            throw new IllegalArgumentException("Invalid order type");
        }

        String oldStatus = trade.getStatus();

        holdingRepository.save(holding);

        trade.setStatus("EXECUTED");
        tradeRepository.save(trade);

        // Save transaction history
        TradeTransactionEntity transaction =
                new TradeTransactionEntity();

        transaction.setTradeOrder(trade);
        transaction.setSymbol(symbol);
        transaction.setOrderType(orderType);
        transaction.setQuantity(orderQuantity);
        transaction.setExecutionPrice(orderPrice);
        transaction.setTotalAmount(
                orderPrice.multiply(BigDecimal.valueOf(orderQuantity))
        );

        transactionRepository.save(transaction);
        tradeAuditService.logEvent(
                trade,
                "ORDER_EXECUTED",
                oldStatus,
                "EXECUTED",

                "Order successfully executed"
        );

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

    private void executeBuy(
            PortfolioHoldingEntity holding,
            int quantity,
            BigDecimal price) {

        int oldQuantity = holding.getQuantity();
        int newQuantity = oldQuantity + quantity;

        BigDecimal oldInvestment =
                holding.getAveragePrice()
                        .multiply(BigDecimal.valueOf(oldQuantity));

        BigDecimal newInvestment =
                price.multiply(BigDecimal.valueOf(quantity));

        BigDecimal averagePrice = oldInvestment
                .add(newInvestment)
                .divide(BigDecimal.valueOf(newQuantity), 4);

        holding.setQuantity(newQuantity);
        holding.setAveragePrice(averagePrice);
        holding.setMarketPrice(price);
    }

    private void executeSell(
            PortfolioHoldingEntity holding,
            int quantity,
            BigDecimal price) {

        if (holding.getQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient holdings to execute SELL order");
        }

        BigDecimal profit = price
                .subtract(holding.getAveragePrice())
                .multiply(BigDecimal.valueOf(quantity));

        holding.setRealizedPnl(
                holding.getRealizedPnl().add(profit));

        holding.setQuantity(holding.getQuantity() - quantity);

        if (holding.getQuantity() == 0) {
            holding.setAveragePrice(BigDecimal.ZERO);
        }

        holding.setMarketPrice(price);
    }

    @Transactional(readOnly = true)
    public PortfolioSummary getPortfolio() {

        List<HoldingResponse> holdings =
                holdingRepository.findAllByQuantityGreaterThan(0)
                        .stream()
                        .map(this::mapHolding)
                        .toList();

        BigDecimal investment = holdings.stream()
                .map(HoldingResponse::investmentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal currentValue = holdings.stream()
                .map(HoldingResponse::currentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal realizedPnl = holdingRepository.findAll()
                .stream()
                .map(PortfolioHoldingEntity::getRealizedPnl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal unrealizedPnl = currentValue.subtract(investment);

        return new PortfolioSummary(
                investment,
                currentValue,
                realizedPnl,
                unrealizedPnl,
                realizedPnl.add(unrealizedPnl),
                holdings
        );
    }

    private HoldingResponse mapHolding(PortfolioHoldingEntity holding) {

        BigDecimal investment = holding.getAveragePrice()
                .multiply(BigDecimal.valueOf(holding.getQuantity()));

        BigDecimal currentValue = holding.getMarketPrice()
                .multiply(BigDecimal.valueOf(holding.getQuantity()));

        BigDecimal unrealizedPnl = currentValue.subtract(investment);

        return new HoldingResponse(
                holding.getSymbol(),
                holding.getQuantity(),
                holding.getAveragePrice(),
                holding.getMarketPrice(),
                investment,
                currentValue,
                holding.getRealizedPnl(),
                unrealizedPnl
        );
    }

    @Transactional
    public HoldingResponse updateMarketPrice(String symbol, BigDecimal marketPrice) {

        if (marketPrice == null ||
                marketPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Market price must be greater than zero");
        }



        PortfolioHoldingEntity holding = holdingRepository
                .findBySymbolForUpdate(symbol.toUpperCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("Holding not found"));

        holding.setMarketPrice(marketPrice);

        return mapHolding(holdingRepository.save(holding));
    }


    @Transactional
    public void updateMarketPrice1(String symbol, BigDecimal marketPrice) {

        if (marketPrice == null ||
                marketPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Market price must be greater than zero");
        }

        String normalizedSymbol = symbol.trim().toUpperCase();

        holdingRepository.findBySymbol(normalizedSymbol)
                .ifPresentOrElse(
                        holding -> {
                            holding.setMarketPrice(marketPrice);
                            holdingRepository.save(holding);

                            System.out.println(
                                    "Portfolio market price updated: "
                                            + normalizedSymbol + " = "
                                            + marketPrice);
                        },
                        () -> System.out.println(
                                "No portfolio holding for "
                                        + normalizedSymbol
                                        + ". Market price received but not persisted.")
                );
    }

}
