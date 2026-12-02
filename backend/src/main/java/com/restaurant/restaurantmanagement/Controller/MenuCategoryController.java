package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.common.MessageResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.CategoryResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.CreateCategoryDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateCategoryDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateCategoryStatusDto;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.MenuCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** D. Categories - manager manages; waiters and chefs only see active ones (handled in the service). */
@RestController
@RequestMapping("/api/categories")
public class MenuCategoryController {

    private final MenuCategoryService categoryService;

    public MenuCategoryController(MenuCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDto create(@Valid @RequestBody CreateCategoryDto dto) {
        return categoryService.createCategory(dto);
    }

    @GetMapping
    public List<CategoryResponseDto> list(@AuthenticationPrincipal AuthUser currentUser,
                                          @RequestParam(required = false) Boolean isActive) {
        return categoryService.listCategories(currentUser, isActive);
    }

    @GetMapping("/{id}")
    public CategoryResponseDto get(@PathVariable Long id, @AuthenticationPrincipal AuthUser currentUser) {
        return categoryService.getCategory(id, currentUser);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public CategoryResponseDto update(@PathVariable Long id, @Valid @RequestBody UpdateCategoryDto dto) {
        return categoryService.updateCategory(id, dto);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public CategoryResponseDto updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateCategoryStatusDto dto) {
        return categoryService.updateStatus(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public MessageResponseDto delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return new MessageResponseDto("Category deleted");
    }
}
