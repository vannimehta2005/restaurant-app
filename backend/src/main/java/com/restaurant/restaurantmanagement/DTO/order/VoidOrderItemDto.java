package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body for PATCH /api/orders/{orderId}/items/{itemId}/void */
public class VoidOrderItemDto {

    @NotBlank(message = "reason is required")
    @Size(max = 255, message = "reason must be at most 255 characters")
    public String reason;
}
