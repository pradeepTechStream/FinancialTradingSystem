package com.financial.trading.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TradeRequest(

        @NotBlank(message = "Stock symbol is required")
        @Pattern(
            regexp = "[A-Za-z0-9.]{1,20}",
            message = "Invalid stock symbol"
        )
        String symbol,

        @NotBlank(message = "Order type is required")
        @Pattern(
            regexp = "BUY|SELL",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Order type must be BUY or SELL"
        )
        String orderType,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be greater than zero")
        @Max(value = 10000, message = "Maximum quantity is 10000")
        Integer quantity,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be positive")
        BigDecimal price

) {}
