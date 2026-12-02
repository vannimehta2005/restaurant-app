package com.restaurant.restaurantmanagement.DTO.report;

import java.math.BigDecimal;

public class TopSellingItemDto {
    public Long menuItemId;
    public String itemName;
    public long quantitySold;
    public BigDecimal revenue;

    public TopSellingItemDto() {
    }

    public TopSellingItemDto(Long menuItemId, String itemName, long quantitySold, BigDecimal revenue) {
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }
}
