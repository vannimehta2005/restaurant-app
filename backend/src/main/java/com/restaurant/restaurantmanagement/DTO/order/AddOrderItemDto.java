package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * One food line. Used inside CreateOrderDto.items and as the body of POST /api/orders/{orderId}/items.
 * The price is NOT sent by the frontend; the backend reads it from the menu.
 */
public class AddOrderItemDto {

    @NotNull(message = "menuItemId is required")
    public Long menuItemId;

    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must be at least 1")
    @Max(value = 100, message = "quantity must be at most 100")
    public Integer quantity;

    /** Example: "Less spicy, no onions". Kept separately for each item. */
    @Size(max = 255, message = "specialInstructions must be at most 255 characters")
    public String specialInstructions;
}
