package com.restaurant.restaurantmanagement.DTO.order;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Short version of an order, used in lists. Fetch one order to see its items. */
public class OrderSummaryDto {
    public Long orderId;
    public String orderNumber;
    public Long tableId;
    public String tableNumber;
    public String createdByName;
    public String assignedChefName;
    public String orderStatus;

    /** Left out of the JSON for chefs, who must not see payment data. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String paymentStatus;

    public BigDecimal totalAmount;
    public long itemCount;               // number of ACTIVE items
    public String notes;
    public LocalDateTime placedAt;
}
