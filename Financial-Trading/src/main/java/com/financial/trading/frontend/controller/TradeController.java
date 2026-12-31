package com.financial.trading.frontend.controller;


import com.financial.trading.frontend.model.*;
import com.financial.trading.frontend.service.TradeApiService;
import com.financial.trading.frontend.view.*;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class TradeController {

    private final TradeEntryPanel tradeView;

    private final OrderBookPanel orderBookView;

    private final TradeApiService apiService;

    private final PortfolioPanel portfolioView;

    private final TransactionPanel transactionView;

    private final AuditPanel auditView;

    public TradeController(
            TradeEntryPanel tradeView,
            OrderBookPanel orderBookView,
            PortfolioPanel portfolioView,
            TradeApiService apiService,
            TransactionPanel transactionView,
            AuditPanel auditView) {

        this.tradeView = tradeView;
        this.orderBookView = orderBookView;
        this.portfolioView = portfolioView;
        this.apiService = apiService;
        this.transactionView = transactionView;
        this.auditView = auditView;

        initializeListeners();
        loadTrades();
        loadPortfolio();
        loadTransactions();
    }

    private void initializeListeners() {

        tradeView.addSubmitListener(e -> submitTrade());
        orderBookView.addEditListener(event -> modifySelectedTrade());

        orderBookView.addRefreshListener(e -> loadTrades());

        orderBookView.addExecuteListener(e -> executeSelectedTrade());

        portfolioView.addRefreshListener(e -> loadPortfolio());

        portfolioView.addPriceListener(e -> updateMarketPrice());

        transactionView.addRefreshListener(e -> loadTransactions());

        auditView.addRefreshListener(e -> loadAuditLogs());

        orderBookView.addCancelListener(event -> cancelSelectedTrade());
    }

    private void loadAuditLogs() {

        auditView.setRefreshEnabled(false);

        new SwingWorker<List<AuditLog>, Void>() {

            @Override
            protected List<AuditLog> doInBackground()
                    throws Exception {

                return apiService.getAllAuditLogs();
            }

            @Override
            protected void done() {

                try {
                    auditView.setAuditLogs(get());

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            null,
                            "Unable to load audit logs: "
                                    + ex.getMessage(),
                            "Audit Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    auditView.setRefreshEnabled(true);
                }
            }

        }.execute();
    }


    private void loadTransactions() {

        transactionView.setRefreshEnabled(false);

        new SwingWorker<List<Transaction>, Void>() {

            @Override
            protected List<Transaction> doInBackground()
                    throws Exception {

                return apiService.getAllTransactions();
            }

            @Override
            protected void done() {

                try {
                    transactionView.setTransactions(get());

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            null,
                            "Unable to load transaction history: "
                                    + ex.getMessage(),
                            "Transaction History Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    transactionView.setRefreshEnabled(true);
                }
            }

        }.execute();
    }


    private void submitTrade() {

        try {

            String symbol = tradeView.getSymbol().toUpperCase();

            String orderType = tradeView.getOrderType();

            int quantity = Integer.parseInt(
                    tradeView.getQuantity()
            );

            BigDecimal price = new BigDecimal(
                    tradeView.getPrice()
            );

            // Validation

            if (!symbol.matches("[A-Z0-9.]{1,20}")) {
                throw new IllegalArgumentException(
                        "Enter a valid stock symbol"
                );
            }

            if (quantity <= 0 || quantity > 10000) {
                throw new IllegalArgumentException(
                        "Quantity must be between 1 and 10000"
                );
            }

            if (price.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Price must be greater than zero"
                );
            }

            TradeOrder trade = new TradeOrder(
                    symbol,
                    orderType,
                    quantity,
                    price
            );

            tradeView.setSubmitEnabled(false);

            tradeView.showMessage(
                    "Submitting trade...",
                    true
            );

            new SwingWorker<TradeOrder, Void>() {

                @Override
                protected TradeOrder doInBackground()
                        throws Exception {

                    return apiService.saveTrade(trade);
                }

                @Override
                protected void done() {

                    try {

                        TradeOrder savedTrade = get();

                        tradeView.showMessage(
                                "Order submitted: " +
                                savedTrade.getOrderReference(),
                                true
                        );

                        tradeView.clearFields();

                        loadTrades();

                    } catch (InterruptedException ex) {

                        Thread.currentThread().interrupt();

                        tradeView.showMessage(
                                "Trade submission interrupted",
                                false
                        );

                    } catch (ExecutionException ex) {

                        Throwable cause = ex.getCause();

                        tradeView.showMessage(
                                cause.getMessage(),
                                false
                        );

                    } finally {

                        tradeView.setSubmitEnabled(true);
                    }
                }

            }.execute();

        } catch (NumberFormatException ex) {

            tradeView.showMessage(
                    "Enter valid numeric quantity and price",
                    false
            );

        } catch (IllegalArgumentException ex) {

            tradeView.showMessage(
                    ex.getMessage(),
                    false
            );
        }
    }

    public void loadTrades() {

        orderBookView.setRefreshEnabled(false);

        new SwingWorker<java.util.List<TradeOrder>, Void>() {

            @Override
            protected java.util.List<TradeOrder> doInBackground()
                    throws Exception {

                return apiService.getAllTrades();
            }

            @Override
            protected void done() {

                try {
                    orderBookView.setTrades(get());

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException ex) {

                    JOptionPane.showMessageDialog(
                            orderBookView,
                            "Unable to load trades: " +
                                    ex.getCause().getMessage()
                    );

                } finally {
                    orderBookView.setRefreshEnabled(true);
                }
            }

        }.execute();
    }


    private void executeSelectedTrade() {

        Long tradeId = orderBookView.getSelectedTradeId();

        if (tradeId == null) {
            JOptionPane.showMessageDialog(
                    null, "Please select an order first.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                null,
                "Are you sure you want to execute this order?",
                "Confirm Trade Execution",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        orderBookView.setExecuteEnabled(false);

        new SwingWorker<TradeOrder, Void>() {

            @Override
            protected TradeOrder doInBackground() throws Exception {
                return apiService.executeTrade(tradeId);
            }

            @Override
            protected void done() {
                try {
                    TradeOrder result = get();

                    JOptionPane.showMessageDialog(
                            null,
                            "Order executed successfully!\n"
                                    + "Reference: " + result.getOrderReference()
                    );

                    loadTrades();
                    loadPortfolio();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Execution failed: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    orderBookView.setExecuteEnabled(true);
                }
            }

        }.execute();

        loadTrades();
        loadPortfolio();
        loadTransactions();
    }

    public void loadPortfolio() {

        portfolioView.setButtonsEnabled(false);

        new SwingWorker<PortfolioSummary, Void>() {

            @Override
            protected PortfolioSummary doInBackground() throws Exception {
                return apiService.getPortfolio();
            }

            @Override
            protected void done() {
                try {
                    portfolioView.setPortfolio(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Unable to load portfolio: " + ex.getMessage()
                    );
                } finally {
                    portfolioView.setButtonsEnabled(true);
                }
            }

        }.execute();
    }

    private void updateMarketPrice() {

        String symbol = portfolioView.getSelectedSymbol();

        if (symbol == null) {
            JOptionPane.showMessageDialog(
                    null, "Please select a holding.");
            return;
        }

        String input = JOptionPane.showInputDialog(
                null,
                "Enter latest market price for " + symbol
        );

        if (input == null || input.isBlank()) {
            return;
        }

        final BigDecimal marketPrice;

        try {
            marketPrice = new BigDecimal(input.trim());

            if (marketPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Enter a valid price greater than zero.");
            return;
        }

        portfolioView.setButtonsEnabled(false);

        new SwingWorker<Holding, Void>() {

            @Override
            protected Holding doInBackground() throws Exception {
                return apiService.updateMarketPrice(symbol, marketPrice);
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadPortfolio();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Unable to update market price: " + ex.getMessage()
                    );
                } finally {
                    portfolioView.setButtonsEnabled(true);
                }
            }

        }.execute();
    }


    private void cancelSelectedTrade() {

        Long tradeId = orderBookView.getSelectedTradeId();

        if (tradeId == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Please select an order to cancel."
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                null,
                "Are you sure you want to cancel this order?",
                "Confirm Order Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        orderBookView.setCancelEnabled(false);

        SwingWorker<TradeOrder, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected TradeOrder doInBackground() throws Exception {
                        return apiService.cancelTrade(tradeId);
                    }

                    @Override
                    protected void done() {

                        try {
                            TradeOrder cancelledTrade = get();

                            JOptionPane.showMessageDialog(
                                    null,
                                    "Order " + cancelledTrade.getOrderReference()
                                            + " cancelled successfully."
                            );

                            loadTrades();
                            loadAuditLogs();

                        } catch (Exception ex) {

                            JOptionPane.showMessageDialog(
                                    null,
                                    "Cancellation failed: " + ex.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            loadTrades();

                        } finally {
                            // Selection and button state are recalculated
                            // when the order book refresh completes.
                        }
                    }
                };

        worker.execute();
    }


    private void modifySelectedTrade() {

        TradeOrder selectedTrade =
                orderBookView.getSelectedTrade();

        if (selectedTrade == null) {

            JOptionPane.showMessageDialog(
                    null,
                    "Please select an order to modify."
            );

            return;
        }

        if (!"NEW".equalsIgnoreCase(selectedTrade.getStatus())) {

            JOptionPane.showMessageDialog(
                    null,
                    "Only NEW orders can be modified."
            );

            return;
        }

        TradeOrder updatedTrade = ModifyTradeDialog.showDialog(
                null,
                selectedTrade
        );

        // User clicked Cancel.
        if (updatedTrade == null) {
            return;
        }

        orderBookView.setEditEnabled(false);
        orderBookView.setCancelEnabled(false);

        SwingWorker<TradeOrder, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected TradeOrder doInBackground() throws Exception {

                        return apiService.modifyTrade(
                                selectedTrade.getId(),
                                updatedTrade
                        );
                    }

                    @Override
                    protected void done() {

                        try {

                            TradeOrder result = get();

                            JOptionPane.showMessageDialog(
                                    null,
                                    "Order modified successfully.\n"
                                            + "Order Reference: "
                                            + result.getOrderReference()
                            );

                            loadTrades();
                            loadAuditLogs();

                        } catch (Exception ex) {

                            JOptionPane.showMessageDialog(
                                    null,
                                    "Unable to modify order: "
                                            + ex.getMessage(),
                                    "Modification Failed",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            loadTrades();
                            loadAuditLogs();
                        }
                    }
                };

        worker.execute();
    }


}
