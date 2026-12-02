package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.constraints.Size;

/** Optional body for PATCH /api/orders/{id}/cancel. */
public class CancelOrderDto {

    @Size(max = 150, message = "reason must be at most 150 characters")
    public String reason;
}
