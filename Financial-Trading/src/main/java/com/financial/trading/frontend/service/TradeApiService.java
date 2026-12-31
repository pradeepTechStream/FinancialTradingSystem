package com.financial.trading.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.financial.trading.frontend.model.*;
import com.financial.trading.frontend.security.UserSession;


import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TradeApiService {

    private static final String BASE_URL =
            "http://localhost:8080/api/trades";

    private final HttpClient httpClient;

    private final ObjectMapper objectMapper;

    public TradeApiService() {

        httpClient = HttpClient.newBuilder()
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    public TradeOrder saveTrade(TradeOrder trade)
            throws Exception {

        //String json = objectMapper.writeValueAsString(trade);
        java.util.Map<String, Object> requestBody = java.util.Map.of(
                "symbol", trade.getSymbol(),
                "orderType", trade.getOrderType(),
                "quantity", trade.getQuantity(),
                "price", trade.getPrice()
        );

        String json = objectMapper.writeValueAsString(requestBody);

        HttpRequest request = authenticatedRequest(BASE_URL)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 201) {
            throw new RuntimeException(
                    "Unable to save trade. HTTP " +
                    response.statusCode() +
                    ": " + response.body()
            );
        }

        return objectMapper.readValue(
                response.body(),
                TradeOrder.class
        );
    }

    public List<TradeOrder> getAllTrades()
            throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header(
                        "Authorization",
                        "Bearer " + UserSession.getToken()
                )
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Unable to fetch trades. HTTP " +
                    response.statusCode()
            );
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<TradeOrder>>() {}
        );
    }


    public TradeOrder executeTrade(Long tradeId) throws Exception {

        HttpRequest request = authenticatedRequest(BASE_URL + "/" + tradeId + "/execute")
                .POST(HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(response.body());
        }

        return objectMapper.readValue(response.body(), TradeOrder.class);
    }

    public PortfolioSummary getPortfolio() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/portfolio"))
                .header("Authorization", "Bearer " + UserSession.getToken())
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(response.body());
        }

        return objectMapper.readValue(
                response.body(), PortfolioSummary.class);
    }

    public Holding updateMarketPrice(
            String symbol, BigDecimal marketPrice) throws Exception {

        String json = objectMapper.writeValueAsString(
                Map.of("marketPrice", marketPrice));


        HttpRequest request = authenticatedRequest("http://localhost:8080/api/portfolio/"
                + symbol + "/market-price")
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(response.body());
        }

        return objectMapper.readValue(response.body(), Holding.class);
    }


    public List<Transaction> getAllTransactions() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/transactions"))
                .header("Authorization", "Bearer " + UserSession.getToken())
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Unable to fetch transactions: " + response.body()
            );
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<Transaction>>() {}
        );
    }

    public List<AuditLog> getAllAuditLogs() throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/audit-logs"))
                .header("Authorization", "Bearer " + UserSession.getToken())
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(response.body());
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<AuditLog>>() {}
        );
    }


    public TradeOrder cancelTrade(Long tradeId) throws Exception {


        HttpRequest request = authenticatedRequest(BASE_URL + "/" + tradeId + "/cancel")
                .POST(HttpRequest.BodyPublishers.noBody())
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Failed to cancel order: " + response.body()
            );
        }

        return objectMapper.readValue(
                response.body(),
                TradeOrder.class
        );
    }


    public TradeOrder modifyTrade(Long tradeId, TradeOrder trade)
            throws Exception {

        Map<String, Object> requestBody = new LinkedHashMap<>();

        requestBody.put("symbol", trade.getSymbol());
        requestBody.put("orderType", trade.getOrderType());
        requestBody.put("quantity", trade.getQuantity());
        requestBody.put("price", trade.getPrice());

        String json = objectMapper.writeValueAsString(requestBody);


        HttpRequest request = authenticatedRequest(BASE_URL + "/" + tradeId)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Failed to modify order: " + response.body()
            );
        }

        return objectMapper.readValue(
                response.body(),
                TradeOrder.class
        );
    }

    public AuthResponse login(
            String username,
            String password) throws Exception {

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("username", username.trim());
        requestBody.put("password", password);

        String json = objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "http://localhost:8080/api/auth/login"
                ))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("Login HTTP Status: " + response.statusCode());
        System.out.println("Login Response: " + response.body());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Login failed. HTTP Status: "
                            + response.statusCode()
                            + ", Response: "
                            + response.body()
            );
        }

        return objectMapper.readValue(
                response.body(),
                AuthResponse.class
        );
    }

    private HttpRequest.Builder authenticatedRequest(String url) {

        if (!UserSession.isLoggedIn()) {
            throw new IllegalStateException(
                    "Please login before accessing the trading system."
            );
        }

        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header(
                        "Authorization",
                        "Bearer " + UserSession.getToken()
                )
                .header("Accept", "application/json");
    }

}
