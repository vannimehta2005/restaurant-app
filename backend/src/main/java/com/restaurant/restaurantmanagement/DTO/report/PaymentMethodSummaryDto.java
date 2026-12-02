package com.restaurant.restaurantmanagement.DTO.report;

import java.math.BigDecimal;

public class PaymentMethodSummaryDto {
    public String paymentMethod;
    public long paymentCount;
    public BigDecimal totalAmount;

    public PaymentMethodSummaryDto() {
    }

    public PaymentMethodSummaryDto(String paymentMethod, long paymentCount, BigDecimal totalAmount) {
        this.paymentMethod = paymentMethod;
        this.paymentCount = paymentCount;
        this.totalAmount = totalAmount;
    }
}
