package com.stocktrading.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class Dtos {
    public record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,@NotBlank @Size(min=3,max=80) String username,@Size(min=6,max=100) String password){}
    public record LoginRequest(@NotBlank String username,@NotBlank String password){}
    public record TradeRequest(@NotBlank String symbol,@Min(1) Integer quantity){}
    public record ProfileUpdateRequest(@Size(min=2,max=120) String fullName,@Email String email){}
}
