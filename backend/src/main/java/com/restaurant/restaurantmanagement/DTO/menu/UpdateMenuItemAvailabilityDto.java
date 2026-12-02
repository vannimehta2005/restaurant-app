package com.restaurant.restaurantmanagement.DTO.menu;

import jakarta.validation.constraints.NotNull;

/** Body for PATCH /api/menu-items/{id}/availability */
public class UpdateMenuItemAvailabilityDto {

    @NotNull(message = "isAvailable is required")
    public Boolean isAvailable;
}
