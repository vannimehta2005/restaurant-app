package com.restaurant.restaurantmanagement.DTO.order;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Full order with all its items. */
public class OrderResponseDto {
    public Long orderId;
    public String orderNumber;
    public Long tableId;
    public String tableNumber;
    public Long createdById;
    public String createdByName;
    public Long assignedChefId;
    public String assignedChefName;
    public String orderStatus;

    // The three payment fields below are left out of the JSON for chefs.
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String paymentStatus;

    public BigDecimal totalAmount;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public BigDecimal paidAmount;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public BigDecimal outstandingAmount;

    public String notes;
    public LocalDateTime placedAt;
    public LocalDateTime acceptedAt;
    public LocalDateTime preparingAt;
    public LocalDateTime readyAt;
    public LocalDateTime servedAt;
    public LocalDateTime cancelledAt;
    public List<OrderItemResponseDto> items;
}
