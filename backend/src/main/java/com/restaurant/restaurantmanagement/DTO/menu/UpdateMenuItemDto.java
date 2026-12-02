package com.restaurant.restaurantmanagement.DTO.menu;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Body for PUT /api/menu-items/{id}.
 * A new price only affects future orders; old orders keep the price they were placed with.
 */
public class UpdateMenuItemDto {

    @NotNull(message = "categoryId is required")
    public Long categoryId;

    @NotBlank(message = "itemName is required")
    @Size(max = 150, message = "itemName must be at most 150 characters")
    public String itemName;

    @Size(max = 255, message = "description must be at most 255 characters")
    public String description;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.01", message = "price must be greater than zero")
    @DecimalMax(value = "100000.00", message = "price must be at most 100000.00")
    @Digits(integer = 6, fraction = 2, message = "price can have at most 2 decimal places")
    public BigDecimal price;
}
