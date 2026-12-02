package com.restaurant.restaurantmanagement.DTO.user;

import jakarta.validation.constraints.NotNull;

/** Body for PATCH /api/users/{id}/status */
public class UpdateUserStatusDto {

    @NotNull(message = "isActive is required")
    public Boolean isActive;
}
