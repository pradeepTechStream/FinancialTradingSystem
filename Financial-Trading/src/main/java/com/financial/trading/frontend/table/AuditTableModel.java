package com.financial.trading.frontend.table;

import com.financial.trading.frontend.model.AuditLog;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Audit ID",
            "Order ID",
            "Order Reference",
            "Symbol",
            "Action",
            "Old Status",
            "New Status",
            "Performed By",
            "Description",
            "Event Time"
    };

    private List<AuditLog> auditLogs = new ArrayList<>();

    public void setAuditLogs(List<AuditLog> auditLogs) {
        this.auditLogs = new ArrayList<>(auditLogs);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return auditLogs.size();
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
            case 9 -> LocalDateTime.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {

        AuditLog audit = auditLogs.get(row);

        return switch (column) {
            case 0 -> audit.getId();
            case 1 -> audit.getOrderId();
            case 2 -> audit.getOrderReference();
            case 3 -> audit.getSymbol();
            case 4 -> audit.getAction();
            case 5 -> audit.getOldStatus();
            case 6 -> audit.getNewStatus();
            case 7 -> audit.getPerformedBy();
            case 8 -> audit.getDescription();
            case 9 -> audit.getEventTime();
            default -> null;
        };
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}