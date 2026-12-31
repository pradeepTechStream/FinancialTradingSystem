package com.financial.trading.frontend.table;

import com.financial.trading.frontend.model.Transaction;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Transaction ID",
            "Order ID",
            "Order Reference",
            "Symbol",
            "Type",
            "Quantity",
            "Execution Price",
            "Total Amount",
            "Executed At"
    };

    private List<Transaction> transactions = new ArrayList<>();

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = new ArrayList<>(transactions);
        fireTableDataChanged();
    }

    public Transaction getTransactionAt(int row) {
        return transactions.get(row);
    }

    @Override
    public int getRowCount() {
        return transactions.size();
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
            case 0, 1 -> Long.class;
            case 5 -> Integer.class;
            case 6, 7 -> BigDecimal.class;
            case 8 -> LocalDateTime.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {

        Transaction transaction = transactions.get(row);

        return switch (column) {
            case 0 -> transaction.getTransactionId();
            case 1 -> transaction.getOrderId();
            case 2 -> transaction.getOrderReference();
            case 3 -> transaction.getSymbol();
            case 4 -> transaction.getOrderType();
            case 5 -> transaction.getQuantity();
            case 6 -> transaction.getExecutionPrice();
            case 7 -> transaction.getTotalAmount();
            case 8 -> transaction.getExecutedAt();
            default -> null;
        };
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
