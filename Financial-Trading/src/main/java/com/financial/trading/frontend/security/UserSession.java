package com.financial.trading.frontend.security;

public final class UserSession {
    private static String token;
    private static String username;
    private static String role;

    private UserSession() {}

    public static void start(String jwt,String loggedInUsername,String userRole) {
        token = jwt;
        username = loggedInUsername;
        role = userRole;
    }

    public static String getToken() {
        return token;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }

    public static boolean isLoggedIn() {
        return token != null && !token.isBlank();
    }

    public static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public static void logout() {
        token = null;
        username = null;
        role = null;
    }

    public static boolean isTrader() {
        return "TRADER".equalsIgnoreCase(role);
    }


}