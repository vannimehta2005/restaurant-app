package com.restaurant.restaurantmanagement.DTO.auth;

import com.restaurant.restaurantmanagement.DTO.user.UserResponseDto;

public class LoginResponseDto {
    public String token;
    public String tokenType;          // always "Bearer"
    public long expiresInMinutes;
    public UserResponseDto user;      // basic user details, including role
}
