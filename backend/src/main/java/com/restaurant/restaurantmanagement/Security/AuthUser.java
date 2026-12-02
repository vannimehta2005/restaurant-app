package com.restaurant.restaurantmanagement.Security;

/**
 * The logged-in user, as seen by controllers and services.
 * Read from the database on every request (never trusted blindly from the token).
 * Use it in a controller with: @AuthenticationPrincipal AuthUser currentUser
 */
public record AuthUser(Long userId, String email, String fullName, String role) {
}
