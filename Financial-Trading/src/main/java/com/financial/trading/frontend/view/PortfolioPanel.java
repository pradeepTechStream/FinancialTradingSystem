package com.financial.trading.frontend.view;

import com.financial.trading.frontend.model.PortfolioSummary;
import com.financial.trading.frontend.renderer.PnlCellRenderer;
import com.financial.trading.frontend.table.PortfolioTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
public class PortfolioPanel extends JPanel {

    private final PortfolioTableModel tableModel =
            new PortfolioTableModel();

    private final JTable table = new JTable(tableModel);

    private final JLabel investmentLabel =
            new JLabel("₹0.00");

    private final JLabel currentValueLabel =
            new JLabel("₹0.00");

    private final JLabel realizedLabel =
            new JLabel("₹0.00");

    private final JLabel unrealizedLabel =
            new JLabel("₹0.00");

    private final JLabel totalPnlLabel =
            new JLabel("₹0.00");

    private final JButton refreshButton =
            new JButton("Refresh Portfolio");

    private final JButton priceButton =
            new JButton("Update Market Price");

    public PortfolioPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Portfolio Management");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel summaryPanel = new JPanel(new GridLayout(1, 5, 10, 10));

        summaryPanel.add(createSummaryCard(
                "Total Investment", investmentLabel));

        summaryPanel.add(createSummaryCard(
                "Current Value", currentValueLabel));

        summaryPanel.add(createSummaryCard(
                "Realized P&L", realizedLabel));

        summaryPanel.add(createSummaryCard(
                "Unrealized P&L", unrealizedLabel));

        summaryPanel.add(createSummaryCard(
                "Total P&L", totalPnlLabel));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(summaryPanel, BorderLayout.CENTER);

        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);

        table.getColumnModel().getColumn(6)
                .setCellRenderer(new PnlCellRenderer());

        table.getColumnModel().getColumn(7)
                .setCellRenderer(new PnlCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(priceButton);
        buttonPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel) {

        JPanel panel = new JPanel(new BorderLayout(5, 10));

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.PLAIN, 12));

        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));

        panel.add(heading, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    public void setPortfolio(PortfolioSummary portfolio) {

        investmentLabel.setText(format(portfolio.totalInvestment()));
        currentValueLabel.setText(format(portfolio.currentValue()));
        realizedLabel.setText(format(portfolio.realizedPnl()));
        unrealizedLabel.setText(format(portfolio.unrealizedPnl()));
        totalPnlLabel.setText(format(portfolio.totalPnl()));

        tableModel.setHoldings(portfolio.holdings());

        setPnlColor(realizedLabel, portfolio.realizedPnl());
        setPnlColor(unrealizedLabel, portfolio.unrealizedPnl());
        setPnlColor(totalPnlLabel, portfolio.totalPnl());
    }

    private String format(BigDecimal value) {
        return "₹" + value.setScale(
                2).toPlainString();
    }

    private void setPnlColor(JLabel label, BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) > 0) {
            label.setForeground(new Color(0, 140, 70));
        } else if (value.compareTo(BigDecimal.ZERO) < 0) {
            label.setForeground(Color.RED);
        } else {
            label.setForeground(Color.BLACK);
        }
    }

    public void addRefreshListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void addPriceListener(ActionListener listener) {
        priceButton.addActionListener(listener);
    }

    public String getSelectedSymbol() {
        int row = table.getSelectedRow();

        if (row < 0) {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(row);
        return tableModel.getValueAt(modelRow, 0).toString();
    }

    public void setButtonsEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
        priceButton.setEnabled(enabled);
    }
}
