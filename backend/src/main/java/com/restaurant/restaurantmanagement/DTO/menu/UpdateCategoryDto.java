package com.restaurant.restaurantmanagement.DTO.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body for PUT /api/categories/{id}. Active/inactive is changed through the status endpoint. */
public class UpdateCategoryDto {

    @NotBlank(message = "categoryName is required")
    @Size(max = 100, message = "categoryName must be at most 100 characters")
    public String categoryName;

    @Size(max = 255, message = "description must be at most 255 characters")
    public String description;
}
