package com.restaurant.restaurantmanagement.DTO.table;

import jakarta.validation.constraints.*;

/** Body for POST /api/tables. The status always starts as AVAILABLE (set by the backend). */
public class CreateTableDto {

    @NotBlank(message = "tableNumber is required")
    @Size(max = 20, message = "tableNumber must be at most 20 characters")
    public String tableNumber;

    @NotNull(message = "capacity is required")
    @Min(value = 1, message = "capacity must be at least 1")
    @Max(value = 50, message = "capacity must be at most 50")
    public Integer capacity;
}
