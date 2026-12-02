package com.restaurant.restaurantmanagement.DTO.payment;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Body for POST /api/orders/{orderId}/payments.
 * The recorder, the time and the order's paymentStatus are set by the backend.
 */
public class CreatePaymentDto {

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    @Digits(integer = 8, fraction = 2, message = "amount can have at most 2 decimal places")
    public BigDecimal amount;

    @NotBlank(message = "paymentMethod is required")
    @Pattern(regexp = "CASH|UPI|CARD|OTHER", message = "paymentMethod must be CASH, UPI, CARD or OTHER")
    public String paymentMethod;

    @Size(max = 100, message = "transactionReference must be at most 100 characters")
    public String transactionReference;
}
