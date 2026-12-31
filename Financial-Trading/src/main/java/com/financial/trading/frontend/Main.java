package com.financial.trading.frontend;

import com.financial.trading.frontend.controller.LoginController;
import com.financial.trading.frontend.controller.TradeController;
import com.financial.trading.frontend.service.TradeApiService;
import com.financial.trading.frontend.view.*;

import javax.swing.*;

public class Main {
    private static TradeApiService apiService;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            apiService=new TradeApiService();
            showLoginScreen();
        });
    }

    public static void showLoginScreen() {

        JFrame loginFrame = new JFrame(
                "Financial Trading System - Login"
        );

        LoginPanel loginPanel = new LoginPanel();

        loginFrame.setContentPane(loginPanel);
        loginFrame.setSize(450, 250);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        new LoginController(
                loginPanel,
                apiService,
                () -> {

                    loginFrame.dispose();

                    openTradingDashboard();
                }
        );

        loginFrame.setVisible(true);
    }

    private static void openTradingDashboard() {
        TradeEntryPanel tradeEntryPanel = new TradeEntryPanel();

        OrderBookPanel orderBookPanel = new OrderBookPanel();

        PortfolioPanel portfolioPanel = new PortfolioPanel();


        TransactionPanel transactionPanel =new TransactionPanel();
        AuditPanel auditPanel = new AuditPanel();

        TradeController controller = new TradeController(
                tradeEntryPanel,
                orderBookPanel,
                portfolioPanel,
                apiService,
                transactionPanel,
                auditPanel
        );

        MainFrame mainFrame = new MainFrame(
                tradeEntryPanel,
                orderBookPanel,
                portfolioPanel,
                transactionPanel,
                auditPanel,
                controller
        );

        mainFrame.setVisible(true);

    }
}
