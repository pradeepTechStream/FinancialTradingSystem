package com.financial.trading.frontend.view;


import com.financial.trading.frontend.model.TradeOrder;
import com.financial.trading.frontend.renderer.OrderTypeCellRenderer;
import com.financial.trading.frontend.renderer.StatusCellRenderer;
import com.financial.trading.frontend.table.TradeTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class OrderBookPanel extends JPanel {

    private final JButton cancelButton =
            new JButton("Cancel Order");

    private final JButton editButton =
            new JButton("Edit Order");

    private final TradeTableModel tableModel =
            new TradeTableModel();

    private final OrderBookTable tradeTable =
            new OrderBookTable(tableModel);

    private final TableRowSorter<TradeTableModel> sorter =
            new TableRowSorter<>(tableModel);

    private final JTextField searchField =
            new JTextField(15);

    private final JComboBox<String> typeFilter =
            new JComboBox<>(
                    new String[]{"ALL", "BUY", "SELL"}
            );

    private final JComboBox<String> statusFilter =
            new JComboBox<>(
                    new String[]{
                            "ALL", "NEW", "EXECUTED",
                            "REJECTED", "CANCELLED"
                    }
            );

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JButton exportButton =
            new JButton("Export CSV");

    private final JLabel countLabel =
            new JLabel("Orders: 0");


    private final JButton executeButton = new JButton("Execute Selected Order");
    public OrderBookPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        createTable();

        add(createHeader(), BorderLayout.NORTH);

        add(new JScrollPane(tradeTable), BorderLayout.CENTER);

        add(createFooter(), BorderLayout.SOUTH);

        addListeners();
    }

    private void createTable() {

        tradeTable.setRowSorter(sorter);

        tradeTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        tradeTable.getColumnModel()
                .getColumn(0).setPreferredWidth(65);

        tradeTable.getColumnModel()
                .getColumn(1).setPreferredWidth(190);

        tradeTable.getColumnModel()
                .getColumn(2).setPreferredWidth(100);

        tradeTable.getColumnModel()
                .getColumn(3).setPreferredWidth(75);

        tradeTable.getColumnModel()
                .getColumn(4).setPreferredWidth(80);

        tradeTable.getColumnModel()
                .getColumn(5).setPreferredWidth(110);

        tradeTable.getColumnModel()
                .getColumn(6).setPreferredWidth(130);

        tradeTable.getColumnModel()
                .getColumn(7).setPreferredWidth(100);

        tradeTable.getColumnModel()
                .getColumn(8).setPreferredWidth(180);

        tradeTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(new OrderTypeCellRenderer());

        tradeTable.getColumnModel()
                .getColumn(7)
                .setCellRenderer(new StatusCellRenderer());

        tradeTable.getSelectionModel().addListSelectionListener(event -> {

            if (!event.getValueIsAdjusting()) {
                updateCancelButtonState();
                updateActionButtonState();
            }
        });
    }

    private void updateActionButtonState() {

        int selectedViewRow = tradeTable.getSelectedRow();

        if (selectedViewRow == -1) {
            editButton.setEnabled(false);
            cancelButton.setEnabled(false);
            return;
        }

        int modelRow = tradeTable.convertRowIndexToModel(
                selectedViewRow
        );

        TradeOrder trade = tableModel.getTradeAt(modelRow);

        boolean isNew = "NEW".equalsIgnoreCase(
                trade.getStatus()
        );

        editButton.setEnabled(isNew);
        cancelButton.setEnabled(isNew);
    }

    private void updateCancelButtonState() {
        int selectedViewRow = tradeTable.getSelectedRow();

        if (selectedViewRow == -1) {
            cancelButton.setEnabled(false);
            return;
        }

        int modelRow = tradeTable.convertRowIndexToModel(selectedViewRow);
        TradeOrder trade = tableModel.getTradeAt(modelRow);
        cancelButton.setEnabled("NEW".equalsIgnoreCase(trade.getStatus()));
    }


    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel titlePanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel("Trade Order Book");

        heading.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        titlePanel.add(heading, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 8)
        );

        filterPanel.add(new JLabel("Search Symbol:"));
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Type:"));
        filterPanel.add(typeFilter);

        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        actions.add(refreshButton);
        actions.add(exportButton);
        actions.add(executeButton);

        cancelButton.setEnabled(false);
        actions.add(cancelButton);

        editButton.setEnabled(false);
        actions.add(editButton);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(filterPanel, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFooter() {

        JPanel footer = new JPanel(new BorderLayout());

        footer.add(countLabel, BorderLayout.WEST);

        JLabel hint = new JLabel(
                "Double-click a row to view trade details"
        );

        footer.add(hint, BorderLayout.EAST);

        return footer;
    }

    private void addListeners() {

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilters();
                    }
                }
        );

        typeFilter.addActionListener(e -> applyFilters());

        statusFilter.addActionListener(e -> applyFilters());

        refreshButton.addActionListener(e -> {
            // The controller handles refresh.
        });

        exportButton.addActionListener(e -> exportCsv());

        tradeTable.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {
                    showSelectedTrade();
                }
            }
        });
    }

    private void applyFilters() {

        List<RowFilter<TradeTableModel, Object>> filters =
                new ArrayList<>();

        String search = searchField.getText().trim();

        if (!search.isEmpty()) {

            filters.add(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search),
                            2
                    )
            );
        }

        String selectedType =
                (String) typeFilter.getSelectedItem();

        if (selectedType != null &&
                !"ALL".equals(selectedType)) {

            filters.add(
                    RowFilter.regexFilter(
                            "^" + Pattern.quote(selectedType) + "$",
                            3
                    )
            );
        }

        String selectedStatus =
                (String) statusFilter.getSelectedItem();

        if (selectedStatus != null &&
                !"ALL".equals(selectedStatus)) {

            filters.add(
                    RowFilter.regexFilter(
                            "^" + Pattern.quote(selectedStatus) + "$",
                            7
                    )
            );
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.andFilter(filters)
            );
        }

        countLabel.setText(
                "Showing " + tradeTable.getRowCount() +
                " of " + tableModel.getRowCount() + " orders"
        );
    }

    public void setTrades(List<TradeOrder> trades) {

        tableModel.setTrades(trades);

        applyFilters();
    }

    private void showSelectedTrade() {

        int viewRow = tradeTable.getSelectedRow();

        if (viewRow < 0) {
            return;
        }

        int modelRow =
                tradeTable.convertRowIndexToModel(viewRow);

        TradeOrder trade = tableModel.getTradeAt(modelRow);

        String details = """
                Order Reference: %s
                Symbol: %s
                Type: %s
                Quantity: %d
                Price: %s
                Total Amount: %s
                Status: %s
                Created At: %s
                """.formatted(
                trade.getOrderReference(),
                trade.getSymbol(),
                trade.getOrderType(),
                trade.getQuantity(),
                trade.getPrice(),
                trade.getTotalAmount(),
                trade.getStatus(),
                trade.getCreatedAt()
        );

        JOptionPane.showMessageDialog(
                this,
                details,
                "Trade Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void exportCsv() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Export Trade Orders");

        chooser.setSelectedFile(
                new File("trade-orders.csv")
        );

        if (chooser.showSaveDialog(this) !=
                JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(file))) {

            writer.write(
                    "Order ID,Reference,Symbol,Type,Quantity," +
                    "Price,Total Amount,Status,Created At"
            );

            writer.newLine();

            for (int viewRow = 0;
                 viewRow < tradeTable.getRowCount();
                 viewRow++) {

                int modelRow =
                        tradeTable.convertRowIndexToModel(viewRow);

                TradeOrder trade =
                        tableModel.getTradeAt(modelRow);

                String line = String.join(",",
                        csv(trade.getId()),
                        csv(trade.getOrderReference()),
                        csv(trade.getSymbol()),
                        csv(trade.getOrderType()),
                        csv(trade.getQuantity()),
                        csv(trade.getPrice()),
                        csv(trade.getTotalAmount()),
                        csv(trade.getStatus()),
                        csv(trade.getCreatedAt())
                );

                writer.write(line);
                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "CSV exported successfully:\n" +
                    file.getAbsolutePath()
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Export failed: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String csv(Object value) {
        String text = value == null ? "" : value.toString();
        if (!text.isEmpty() &&
                "=+-@".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    public void addRefreshListener(
            java.awt.event.ActionListener listener) {

        refreshButton.addActionListener(listener);
    }

    public void setRefreshEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
    }

    public void addExecuteListener(ActionListener listener) {
        executeButton.addActionListener(listener);
    }

    public Long getSelectedTradeId() {
        int viewRow = tradeTable.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow = tradeTable.convertRowIndexToModel(viewRow);
        return tableModel.getTradeAt(modelRow).getId();

        //return (Long) tableModel.getValueAt(modelRow, 0);
    }

    public void addCancelListener(ActionListener listener) {
        cancelButton.addActionListener(listener);
    }

    public void setCancelEnabled(boolean enabled) {
        cancelButton.setEnabled(enabled);
    }

    public void setExecuteEnabled(boolean enabled) {
        executeButton.setEnabled(enabled);
    }

    public TradeOrder getSelectedTrade() {

        int selectedViewRow = tradeTable.getSelectedRow();

        if (selectedViewRow == -1) {
            return null;
        }

        int modelRow = tradeTable.convertRowIndexToModel(
                selectedViewRow
        );

        return tableModel.getTradeAt(modelRow);
    }

    public void addEditListener(ActionListener listener) {
        editButton.addActionListener(listener);
    }

    public void setEditEnabled(boolean enabled) {
        editButton.setEnabled(enabled);
    }
}
