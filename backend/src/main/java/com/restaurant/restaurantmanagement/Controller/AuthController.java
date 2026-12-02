package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.auth.LoginRequestDto;
import com.restaurant.restaurantmanagement.DTO.auth.LoginResponseDto;
import com.restaurant.restaurantmanagement.DTO.user.UserResponseDto;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** A. Authentication. Only /login is public; /me needs a token. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto dto) {
        return authService.login(dto);
    }

    @GetMapping("/me")
    public UserResponseDto me(@AuthenticationPrincipal AuthUser currentUser) {
        return authService.getCurrentUser(currentUser);
    }
}
