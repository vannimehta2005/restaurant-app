package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body for POST /api/orders.
 * There is no orderStatus, paymentStatus, totalAmount, createdBy or assignedChef here on purpose:
 * the backend decides all of those.
 */
public class CreateOrderDto {

    @NotNull(message = "tableId is required")
    public Long tableId;

    @Size(max = 255, message = "notes must be at most 255 characters")
    public String notes;

    @NotEmpty(message = "an order needs at least one item")
    @Size(max = 50, message = "an order can have at most 50 item lines at creation")
    public List<@NotNull(message = "items cannot contain null") @Valid AddOrderItemDto> items;
}
