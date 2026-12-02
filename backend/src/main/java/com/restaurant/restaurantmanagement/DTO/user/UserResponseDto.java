package com.restaurant.restaurantmanagement.DTO.user;

import java.time.LocalDateTime;

/** What the frontend gets about a user. Never contains the password or passwordHash. */
public class UserResponseDto {
    public Long userId;
    public String fullName;
    public String email;
    public String role;
    public String phone;
    public Boolean isActive;
    public LocalDateTime createdAt;
}
