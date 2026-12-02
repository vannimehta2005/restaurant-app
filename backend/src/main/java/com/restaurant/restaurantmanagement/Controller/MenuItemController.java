package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.common.MessageResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.CreateMenuItemDto;
import com.restaurant.restaurantmanagement.DTO.menu.MenuItemResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateMenuItemAvailabilityDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateMenuItemDto;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** E. Menu items - manager manages; everyone logged in can view (non-managers see only available items). */
@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemResponseDto create(@Valid @RequestBody CreateMenuItemDto dto) {
        return menuItemService.createMenuItem(dto);
    }

    @GetMapping
    public List<MenuItemResponseDto> list(@AuthenticationPrincipal AuthUser currentUser,
                                          @RequestParam(required = false) Boolean isAvailable) {
        return menuItemService.listMenuItems(currentUser, isAvailable);
    }

    @GetMapping("/category/{categoryId}")
    public List<MenuItemResponseDto> listByCategory(@PathVariable Long categoryId,
                                                    @AuthenticationPrincipal AuthUser currentUser) {
        return menuItemService.listByCategory(categoryId, currentUser);
    }

    @GetMapping("/{id}")
    public MenuItemResponseDto get(@PathVariable Long id, @AuthenticationPrincipal AuthUser currentUser) {
        return menuItemService.getMenuItem(id, currentUser);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public MenuItemResponseDto update(@PathVariable Long id, @Valid @RequestBody UpdateMenuItemDto dto) {
        return menuItemService.updateMenuItem(id, dto);
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('MANAGER')")
    public MenuItemResponseDto updateAvailability(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateMenuItemAvailabilityDto dto) {
        return menuItemService.updateAvailability(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public MessageResponseDto delete(@PathVariable Long id) {
        menuItemService.deleteMenuItem(id);
        return new MessageResponseDto("Menu item deleted");
    }
}
