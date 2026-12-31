package com.financial.trading.frontend.view;

import com.financial.trading.frontend.model.AuditLog;
import com.financial.trading.frontend.renderer.AuditActionRenderer;
import com.financial.trading.frontend.table.AuditTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.regex.Pattern;

public class AuditPanel extends JPanel {

    private final AuditTableModel tableModel =
            new AuditTableModel();

    private final JTable table = new JTable(tableModel);

    private final TableRowSorter<AuditTableModel> sorter =
            new TableRowSorter<>(tableModel);

    private final JTextField searchField = new JTextField(18);

    private final JButton refreshButton =
            new JButton("Refresh Audit Logs");

    private final JLabel countLabel =
            new JLabel("Audit records: 0");

    public AuditPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        initializeTable();
        initializeUI();
        initializeListeners();
    }

    private void initializeTable() {

        table.setRowHeight(28);
        table.setRowSorter(sorter);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel()
                .getColumn(4)
                .setCellRenderer(new AuditActionRenderer());

        int[] widths = {
                80, 80, 160, 90, 150,
                100, 100, 110, 250, 180
        };

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }
    }

    private void initializeUI() {

        JLabel title = new JLabel("Trade Audit Logs");

        title.setFont(new Font(
                "Arial", Font.BOLD, 22));

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        controls.add(new JLabel("Search:"));
        controls.add(searchField);
        controls.add(refreshButton);

        JPanel topPanel = new JPanel(
                new BorderLayout(10, 10));

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(controls, BorderLayout.CENTER);

        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        footer.add(countLabel);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void initializeListeners() {

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilter();
                    }
                }
        );
    }

    private void applyFilter() {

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

    public void setAuditLogs(List<AuditLog> logs) {

        tableModel.setAuditLogs(logs);

        applyFilter();
    }

    private void updateCount() {
        countLabel.setText(
                "Audit records: " + table.getRowCount());
    }

    public void addRefreshListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void setRefreshEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
    }
}
