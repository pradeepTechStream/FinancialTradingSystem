package com.financial.trading.frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.financial.trading.frontend.model.MarketPriceUpdate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

public class MarketWebSocketClient implements WebSocket.Listener {

    private final ObjectMapper objectMapper;
    private final Consumer<MarketPriceUpdate> listener;
    private final Consumer<Boolean> connectionListener;

    private volatile WebSocket webSocket;
    private final StringBuilder messageBuffer = new StringBuilder();

    public MarketWebSocketClient(
            Consumer<MarketPriceUpdate> listener,
            Consumer<Boolean> connectionListener) {

        this.listener = listener;
        this.connectionListener = connectionListener;

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public void connect() {

        System.out.println("Connecting to market WebSocket...");

        HttpClient client = HttpClient.newHttpClient();

        client.newWebSocketBuilder()
                .buildAsync(
                        URI.create("ws://localhost:8080/ws/market-data"),
                        this
                )
                .whenComplete((socket, error) -> {

                    if (error != null) {
                        System.err.println(
                                "WebSocket connection failed: "
                                        + error.getMessage());

                        connectionListener.accept(false);
                    } else {
                        webSocket = socket;
                    }
                });
    }

    @Override
    public void onOpen(WebSocket webSocket) {

        System.out.println("WebSocket connected successfully!");

        this.webSocket = webSocket;
        connectionListener.accept(true);

        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(
            WebSocket webSocket,
            CharSequence data,
            boolean last) {

        messageBuffer.append(data);

        if (last) {
            try {
                MarketPriceUpdate update =
                        objectMapper.readValue(
                                messageBuffer.toString(),
                                MarketPriceUpdate.class);

                System.out.println(
                        "Market update received: " + update.symbol()
                                + " = " + update.price());

                listener.accept(update);

            } catch (Exception exception) {
                exception.printStackTrace();

            } finally {
                messageBuffer.setLength(0);
            }
        }

        webSocket.request(1);
        return null;
    }

    @Override
    public CompletionStage<?> onClose(
            WebSocket webSocket,
            int statusCode,
            String reason) {

        System.out.println(
                "WebSocket closed: " + statusCode + " " + reason);

        connectionListener.accept(false);
        return null;
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {

        System.err.println(
                "WebSocket error: " + error.getMessage());

        connectionListener.accept(false);
    }

    public void disconnect() {

        if (webSocket != null) {
            webSocket.sendClose(
                    WebSocket.NORMAL_CLOSURE,
                    "Application closed"
            );
        }

        connectionListener.accept(false);
    }
}