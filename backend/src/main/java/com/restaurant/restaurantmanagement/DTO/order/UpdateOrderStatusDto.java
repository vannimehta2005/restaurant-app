package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Body for PATCH /api/orders/{id}/status (chef only).
 * A chef can only move an order to PREPARING or READY. ACCEPTED, SERVED and CANCELLED
 * have their own endpoints.
 */
public class UpdateOrderStatusDto {

    @NotBlank(message = "orderStatus is required")
    @Pattern(regexp = "PREPARING|READY", message = "orderStatus must be PREPARING or READY")
    public String orderStatus;
}
