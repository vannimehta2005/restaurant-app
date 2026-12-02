package com.restaurant.restaurantmanagement.DTO.order;

import jakarta.validation.constraints.NotNull;

/** Body for POST /api/orders/{orderId}/collaborators. Only active waiters can be added. */
public class AddCollaboratorDto {

    @NotNull(message = "userId is required")
    public Long userId;
}
