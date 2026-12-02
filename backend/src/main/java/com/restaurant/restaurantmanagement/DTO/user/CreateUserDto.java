package com.restaurant.restaurantmanagement.DTO.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body for POST /api/users (manager creates a staff account). */
public class CreateUserDto {

    @NotBlank(message = "fullName is required")
    @Size(max = 100, message = "fullName must be at most 100 characters")
    public String fullName;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 150, message = "email must be at most 150 characters")
    public String email;

    @NotBlank(message = "password is required")
    @Size(min = 8, max = 72, message = "password must be 8 to 72 characters")
    public String password;

    /** Only staff roles can be created here. MANAGER accounts cannot be created through the API. */
    @NotBlank(message = "role is required")
    @Pattern(regexp = "WAITER|CHEF", message = "role must be WAITER or CHEF")
    public String role;

    @Size(max = 20, message = "phone must be at most 20 characters")
    public String phone;
}
