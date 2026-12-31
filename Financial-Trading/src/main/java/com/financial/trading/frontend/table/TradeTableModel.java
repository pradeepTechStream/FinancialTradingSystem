package com.financial.trading.frontend.table;


import com.financial.trading.frontend.model.TradeOrder;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class TradeTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Order ID",
            "Reference",
            "Symbol",
            "Type",
            "Quantity",
            "Price",
            "Total Amount",
            "Status",
            "Created At"
    };

    private List<TradeOrder> trades = new ArrayList<>();

    public void setTrades(List<TradeOrder> trades) {
        this.trades = new ArrayList<>(trades);
        fireTableDataChanged();
    }

    public TradeOrder getTradeAt(int row) {
        return trades.get(row);
    }

    @Override
    public int getRowCount() {
        return trades.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {

        return switch (column) {

            case 0 -> Long.class;
            case 4 -> Integer.class;
            case 5, 6 -> java.math.BigDecimal.class;
            case 8 -> java.time.LocalDateTime.class;

            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {

        TradeOrder trade = trades.get(row);

        return switch (column) {

            case 0 -> trade.getId();
            case 1 -> trade.getOrderReference();
            case 2 -> trade.getSymbol();
            case 3 -> trade.getOrderType();
            case 4 -> trade.getQuantity();
            case 5 -> trade.getPrice();
            case 6 -> trade.getTotalAmount();
            case 7 -> trade.getStatus();
            case 8 -> trade.getCreatedAt();

            default -> null;
        };
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }



}
