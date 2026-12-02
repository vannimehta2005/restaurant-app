package com.restaurant.restaurantmanagement.DTO.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponseDto {
    public Long paymentId;
    public Long orderId;
    public String orderNumber;
    public BigDecimal amount;
    public String paymentMethod;
    public String transactionReference;
    public Long recordedById;
    public String recordedByName;
    public LocalDateTime paymentTime;
    public LocalDateTime createdAt;
}
