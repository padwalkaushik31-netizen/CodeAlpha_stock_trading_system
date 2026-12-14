package com.stocktrading.dto;

import com.stocktrading.trading.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class OrderDtos {
    public record CreateOrderRequest(
        @NotNull OrderSide side,
        @NotNull OrderType type,
        @NotBlank String symbol,
        @NotNull @Min(1) Integer quantity,
        BigDecimal limitPrice,
        BigDecimal triggerPrice
    ) {}
}
