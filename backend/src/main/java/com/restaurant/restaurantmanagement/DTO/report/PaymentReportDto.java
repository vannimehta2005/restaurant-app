package com.restaurant.restaurantmanagement.DTO.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Money actually collected in the date range (by payment time). */
public class PaymentReportDto {
    public LocalDate from;
    public LocalDate to;
    public long paymentCount;
    public BigDecimal totalCollected;
    public List<PaymentMethodSummaryDto> byMethod;
}
