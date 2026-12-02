package com.restaurant.restaurantmanagement.DTO.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailySalesDto {
    public LocalDate date;
    public long orders;
    public BigDecimal sales;

    public DailySalesDto() {
    }

    public DailySalesDto(LocalDate date, long orders, BigDecimal sales) {
        this.date = date;
        this.orders = orders;
        this.sales = sales;
    }
}
