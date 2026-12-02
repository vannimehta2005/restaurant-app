package com.restaurant.restaurantmanagement.DTO.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body for PUT /api/users/{id}.
 * The role cannot be changed here on purpose (no privilege changes through an update).
 */
public class UpdateUserDto {

    @NotBlank(message = "fullName is required")
    @Size(max = 100, message = "fullName must be at most 100 characters")
    public String fullName;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 150, message = "email must be at most 150 characters")
    public String email;

    @Size(max = 20, message = "phone must be at most 20 characters")
    public String phone;

    /** Optional. Send it only to reset the staff member's password. */
    @Size(min = 8, max = 72, message = "password must be 8 to 72 characters")
    public String newPassword;
}
