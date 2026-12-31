package com.financial.trading.frontend.controller;

import com.financial.trading.frontend.model.AuthResponse;
import com.financial.trading.frontend.security.UserSession;
import com.financial.trading.frontend.service.TradeApiService;
import com.financial.trading.frontend.view.LoginPanel;

import javax.swing.*;

public class LoginController {

    private final LoginPanel loginPanel;
    private final TradeApiService apiService;
    private final Runnable onLoginSuccess;

    public LoginController(
            LoginPanel loginPanel,
            TradeApiService apiService,
            Runnable onLoginSuccess) {

        this.loginPanel = loginPanel;
        this.apiService = apiService;
        this.onLoginSuccess = onLoginSuccess;

        loginPanel.addLoginListener(
                event -> login()
        );
    }

    private void login() {

        String username = loginPanel.getUsername();
        String password = loginPanel.getPassword();

        if (username.isBlank() || password.isBlank()) {
            loginPanel.showMessage(
                    "Username and password are required."
            );
            return;
        }

        loginPanel.setLoginEnabled(false);

        SwingWorker<AuthResponse, Void> worker =
                new SwingWorker<>() {

            @Override
            protected AuthResponse doInBackground()
                    throws Exception {

                return apiService.login(
                        username,
                        password
                );
            }

            @Override
            protected void done() {

                try {

                    AuthResponse response = get();

                    UserSession.start(
                            response.token(),
                            response.username(),
                            response.role()
                    );

                    onLoginSuccess.run();

                } catch (Exception ex) {

                    ex.printStackTrace();

                    Throwable cause = ex.getCause();

                    String errorMessage = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                    loginPanel.showMessage(
                            "Login failed: " + errorMessage
                    );

                } finally {

                    loginPanel.setLoginEnabled(true);
                }
            }
        };

        worker.execute();
    }
}
