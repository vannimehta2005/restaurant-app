package com.restaurant.restaurantmanagement.DTO.report;

import java.time.LocalDate;
import java.util.Map;

/** Orders placed in the date range, counted by status. */
public class OrderReportDto {
    public LocalDate from;
    public LocalDate to;
    public long totalOrders;
    public Map<String, Long> ordersByStatus;
    /** Payment status counts, cancelled orders excluded. */
    public Map<String, Long> ordersByPaymentStatus;
}
