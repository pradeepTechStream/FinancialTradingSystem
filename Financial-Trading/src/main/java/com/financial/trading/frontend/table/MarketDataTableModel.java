package com.financial.trading.frontend.table;

import com.financial.trading.frontend.model.MarketPriceUpdate;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class MarketDataTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Symbol",
            "Market Price",
            "Previous Price",
            "Change",
            "Change %",
            "Last Updated"
    };

    private final List<MarketPriceUpdate> marketData =
            new ArrayList<>();

    @Override
    public int getRowCount() {
        return marketData.size();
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
    public Object getValueAt(int row, int column) {

        MarketPriceUpdate update = marketData.get(row);

        return switch (column) {
            case 0 -> update.symbol();
            case 1 -> update.price();
            case 2 -> update.previousPrice();
            case 3 -> update.change();
            case 4 -> update.changePercent() + "%";
            case 5 -> update.timestamp();
            default -> "";
        };
    }

    public void updatePrice(MarketPriceUpdate update) {

        for (int i = 0; i < marketData.size(); i++) {

            if (marketData.get(i).symbol()
                    .equalsIgnoreCase(update.symbol())) {

                marketData.set(i, update);
                fireTableRowsUpdated(i, i);
                return;
            }
        }

        marketData.add(update);
        fireTableRowsInserted(
                marketData.size() - 1,
                marketData.size() - 1
        );
    }
}