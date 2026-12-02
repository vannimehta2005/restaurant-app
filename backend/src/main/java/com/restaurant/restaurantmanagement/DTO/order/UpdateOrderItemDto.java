package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Body for PATCH /api/orders/{orderId}/items/{itemId}.
 * Send only the field(s) you want to change. Send specialInstructions as "" to clear it.
 */
public class UpdateOrderItemDto {

    @Min(value = 1, message = "quantity must be at least 1")
    @Max(value = 100, message = "quantity must be at most 100")
    public Integer quantity;

    @Size(max = 255, message = "specialInstructions must be at most 255 characters")
    public String specialInstructions;
}
