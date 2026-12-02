package com.restaurant.restaurantmanagement.DTO.menu;

import jakarta.validation.constraints.NotNull;

/** Body for PATCH /api/categories/{id}/status */
public class UpdateCategoryStatusDto {

    @NotNull(message = "isActive is required")
    public Boolean isActive;
}
