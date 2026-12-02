package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.menu.CreateMenuItemDto;
import com.restaurant.restaurantmanagement.DTO.menu.MenuItemResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateMenuItemAvailabilityDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateMenuItemDto;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.MenuCategory;
import com.restaurant.restaurantmanagement.Model.MenuItem;
import com.restaurant.restaurantmanagement.Repo.IMenuCategoryRepo;
import com.restaurant.restaurantmanagement.Repo.IMenuItemRepo;
import com.restaurant.restaurantmanagement.Repo.IOrderItemRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.Role;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MenuItemService {

    private final IMenuItemRepo menuItemRepo;
    private final IMenuCategoryRepo categoryRepo;
    private final IOrderItemRepo orderItemRepo;

    public MenuItemService(IMenuItemRepo menuItemRepo, IMenuCategoryRepo categoryRepo,
                           IOrderItemRepo orderItemRepo) {
        this.menuItemRepo = menuItemRepo;
        this.categoryRepo = categoryRepo;
        this.orderItemRepo = orderItemRepo;
    }

    @Transactional
    public MenuItemResponseDto createMenuItem(CreateMenuItemDto dto) {
        MenuCategory category = findCategory(dto.categoryId);

        MenuItem item = new MenuItem();
        item.category = category;
        item.itemName = dto.itemName.trim();
        item.description = TextUtil.clean(dto.description);
        item.price = dto.price.setScale(2, RoundingMode.HALF_UP);
        item.isAvailable = true;
        item.createdAt = LocalDateTime.now();
        item.updatedAt = item.createdAt;
        return DtoMapper.toMenuItemDto(menuItemRepo.save(item));
    }

    /**
     * Managers see every item (optionally filtered by availability).
     * Waiters and chefs only see items that are available and belong to an active category.
     */
    @Transactional(readOnly = true)
    public List<MenuItemResponseDto> listMenuItems(AuthUser user, Boolean isAvailable) {
        List<MenuItem> items;
        if (Role.MANAGER.equals(user.role())) {
            items = isAvailable == null
                    ? menuItemRepo.findAll(Sort.by("itemName"))
                    : menuItemRepo.findByIsAvailable(isAvailable);
        } else {
            items = menuItemRepo.findByIsAvailableAndCategory_IsActive(true, true);
        }
        return items.stream().map(DtoMapper::toMenuItemDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponseDto> listByCategory(Long categoryId, AuthUser user) {
        findCategory(categoryId); // 404 if the category does not exist
        List<MenuItem> items = Role.MANAGER.equals(user.role())
                ? menuItemRepo.findByCategory_CategoryId(categoryId)
                : menuItemRepo.findByCategory_CategoryIdAndIsAvailableAndCategory_IsActive(categoryId, true, true);
        return items.stream().map(DtoMapper::toMenuItemDto).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemResponseDto getMenuItem(Long id, AuthUser user) {
        MenuItem item = findItem(id);
        if (!Role.MANAGER.equals(user.role())) {
            boolean visible = Boolean.TRUE.equals(item.isAvailable) && Boolean.TRUE.equals(item.category.isActive);
            if (!visible) {
                throw new NotFoundException("Menu item not found with id " + id);
            }
        }
        return DtoMapper.toMenuItemDto(item);
    }

    @Transactional
    public MenuItemResponseDto updateMenuItem(Long id, UpdateMenuItemDto dto) {
        MenuItem item = findItem(id);
        item.category = findCategory(dto.categoryId);
        item.itemName = dto.itemName.trim();
        item.description = TextUtil.clean(dto.description);
        item.price = dto.price.setScale(2, RoundingMode.HALF_UP);
        item.updatedAt = LocalDateTime.now();
        return DtoMapper.toMenuItemDto(menuItemRepo.save(item));
    }

    @Transactional
    public MenuItemResponseDto updateAvailability(Long id, UpdateMenuItemAvailabilityDto dto) {
        MenuItem item = findItem(id);
        item.isAvailable = dto.isAvailable;
        item.updatedAt = LocalDateTime.now();
        return DtoMapper.toMenuItemDto(menuItemRepo.save(item));
    }

    @Transactional
    public void deleteMenuItem(Long id) {
        MenuItem item = findItem(id);
        if (orderItemRepo.existsByMenuItem_ItemId(id)) {
            throw new ConflictException("'" + item.itemName + "' appears in past orders and cannot be deleted. "
                    + "Mark it as unavailable instead.");
        }
        menuItemRepo.delete(item);
    }

    private MenuItem findItem(Long id) {
        return menuItemRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Menu item not found with id " + id));
    }

    private MenuCategory findCategory(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found with id " + id));
    }
}
