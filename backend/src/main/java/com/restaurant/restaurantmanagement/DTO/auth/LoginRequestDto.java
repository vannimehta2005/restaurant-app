package com.restaurant.restaurantmanagement.DTO.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequestDto {

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 150)
    public String email;

    @NotBlank(message = "password is required")
    @Size(max = 200)
    public String password;
}
