package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.user.*;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** B. User management - MANAGER only. */
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('MANAGER')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto create(@Valid @RequestBody CreateUserDto dto) {
        return userService.createUser(dto);
    }

    @GetMapping
    public List<UserResponseDto> list(@RequestParam(required = false) String role,
                                      @RequestParam(required = false) Boolean isActive) {
        return userService.listUsers(role, isActive);
    }

    /** Managers and waiters: active waiters (id + name only), for choosing order collaborators. */
    @GetMapping("/waiters")
    @PreAuthorize("hasAnyRole('MANAGER','WAITER')")
    public List<WaiterOptionDto> waiters() {
        return userService.listActiveWaiters();
    }

    @GetMapping("/{id}")
    public UserResponseDto get(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PutMapping("/{id}")
    public UserResponseDto update(@PathVariable Long id, @Valid @RequestBody UpdateUserDto dto) {
        return userService.updateUser(id, dto);
    }

    @PatchMapping("/{id}/status")
    public UserResponseDto updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserStatusDto dto,
                                        @AuthenticationPrincipal AuthUser currentUser) {
        return userService.updateStatus(id, dto, currentUser);
    }
}
