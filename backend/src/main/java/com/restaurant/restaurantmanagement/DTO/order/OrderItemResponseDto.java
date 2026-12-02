package com.restaurant.restaurantmanagement.DTO.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderItemResponseDto {
    public Long orderItemId;
    public Long menuItemId;
    public String itemName;              // the name at the time of ordering
    public Integer quantity;
    public BigDecimal unitPrice;         // the price at the time of ordering
    public BigDecimal itemTotal;
    public String specialInstructions;
    public String itemStatus;            // ACTIVE or VOIDED
    public String voidReason;
    public LocalDateTime addedAt;
    public LocalDateTime voidedAt;
}
