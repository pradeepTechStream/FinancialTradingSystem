package com.financial.trading.frontend.view;

import com.financial.trading.frontend.model.Transaction;
import com.financial.trading.frontend.renderer.TransactionTypeRenderer;
import com.financial.trading.frontend.table.TransactionTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

import java.awt.*;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

public class TransactionPanel extends JPanel {

    private final TransactionTableModel tableModel =
            new TransactionTableModel();

    private final JTable table = new JTable(tableModel);

    private final TableRowSorter<TransactionTableModel> sorter =
            new TableRowSorter<>(tableModel);

    private final JTextField searchField = new JTextField(18);

    private final JButton refreshButton =
            new JButton("Refresh");

    private final JButton exportButton =
            new JButton("Export CSV");

    private final JLabel countLabel =
            new JLabel("Transactions: 0");

    public TransactionPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        initializeTable();
        initializeUI();
        initializeListeners();
    }

    private void initializeTable() {

        table.setRowHeight(30);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setAutoCreateRowSorter(false);
        table.setRowSorter(sorter);

        table.setFillsViewportHeight(true);

        table.getColumnModel()
                .getColumn(4)
                .setCellRenderer(
                        new TransactionTypeRenderer());

        table.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        int[] widths = {
                110, 80, 170, 100, 80,
                90, 130, 130, 180
        };

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }
    }

    private void initializeUI() {

        JLabel title = new JLabel("Transaction History");

        title.setFont(new Font(
                "Arial", Font.BOLD, 22));

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Search Symbol:"));
        searchPanel.add(searchField);
        searchPanel.add(refreshButton);
        searchPanel.add(exportButton);

        JPanel topPanel = new JPanel(
                new BorderLayout(10, 10));

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        footer.add(countLabel);

        add(topPanel, BorderLayout.NORTH);

        add(new JScrollPane(table),
                BorderLayout.CENTER);

        add(footer, BorderLayout.SOUTH);
    }

    private void initializeListeners() {

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applySearch();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applySearch();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applySearch();
                    }
                }
        );

        exportButton.addActionListener(e -> exportCsv());
    }

    private void applySearch() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search),
                            3
                    )
            );
        }

        updateCount();
    }

    public void setTransactions(List<Transaction> transactions) {

        tableModel.setTransactions(transactions);

        applySearch();
        updateCount();
    }

    private void updateCount() {

        countLabel.setText(
                "Transactions: " + table.getRowCount()
        );
    }

    private void exportCsv() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
                new File("transaction-history.csv"));

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file))) {

            writer.write(
                    "Transaction ID,Order ID,Order Reference,"
                    + "Symbol,Type,Quantity,Execution Price,"
                    + "Total Amount,Executed At"
            );

            writer.newLine();

            for (int viewRow = 0;
                 viewRow < table.getRowCount();
                 viewRow++) {

                int modelRow =
                        table.convertRowIndexToModel(viewRow);

                Transaction transaction =
                        tableModel.getTransactionAt(modelRow);

                writer.write(
                        csv(transaction.getTransactionId()) + ","
                        + csv(transaction.getOrderId()) + ","
                        + csv(transaction.getOrderReference()) + ","
                        + csv(transaction.getSymbol()) + ","
                        + csv(transaction.getOrderType()) + ","
                        + csv(transaction.getQuantity()) + ","
                        + csv(transaction.getExecutionPrice()) + ","
                        + csv(transaction.getTotalAmount()) + ","
                        + csv(transaction.getExecutedAt())
                );

                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "CSV exported successfully!"
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Export failed: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String csv(Object value) {

        String text = value == null
                ? ""
                : value.toString();

        // Prevent spreadsheet formula injection.
        if (!text.isEmpty()
                && "=+-@".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }

        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    public void addRefreshListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void setRefreshEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
    }
}
