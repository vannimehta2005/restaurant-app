package com.restaurant.restaurantmanagement.DTO.table;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Body for PATCH /api/tables/{id}/status */
public class UpdateTableStatusDto {

    @NotBlank(message = "tableStatus is required")
    @Pattern(regexp = "AVAILABLE|OCCUPIED|RESERVED", message = "tableStatus must be AVAILABLE, OCCUPIED or RESERVED")
    public String tableStatus;
}
