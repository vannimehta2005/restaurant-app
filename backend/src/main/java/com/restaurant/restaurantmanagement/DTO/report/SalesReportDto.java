package com.restaurant.restaurantmanagement.DTO.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Sales = orders that reached SERVED, counted on the day they were served. */
public class SalesReportDto {
    public LocalDate from;
    public LocalDate to;
    public long totalOrders;
    public BigDecimal totalSales;
    public BigDecimal averageOrderValue;
    public List<DailySalesDto> dailySales;
}
