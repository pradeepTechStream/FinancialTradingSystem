package com.financial.trading.frontend.table;

import com.financial.trading.frontend.model.Holding;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PortfolioTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Symbol", "Quantity", "Average Price",
            "Market Price", "Investment",
            "Current Value", "Realized P&L", "Unrealized P&L"
    };

    private List<Holding> holdings = new ArrayList<>();

    public void setHoldings(List<Holding> holdings) {
        this.holdings = new ArrayList<>(holdings);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return holdings.size();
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
            case 1 -> Integer.class;
            case 2, 3, 4, 5, 6, 7 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        Holding h = holdings.get(row);

        return switch (column) {
            case 0 -> h.symbol();
            case 1 -> h.quantity();
            case 2 -> h.averagePrice();
            case 3 -> h.marketPrice();
            case 4 -> h.investmentValue();
            case 5 -> h.currentValue();
            case 6 -> h.realizedPnl();
            case 7 -> h.unrealizedPnl();
            default -> null;
        };
    }
}
