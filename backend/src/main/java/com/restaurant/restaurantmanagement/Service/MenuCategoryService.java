package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.menu.CategoryResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.CreateCategoryDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateCategoryDto;
import com.restaurant.restaurantmanagement.DTO.menu.UpdateCategoryStatusDto;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.MenuCategory;
import com.restaurant.restaurantmanagement.Repo.IMenuCategoryRepo;
import com.restaurant.restaurantmanagement.Repo.IMenuItemRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.Role;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuCategoryService {

    private final IMenuCategoryRepo categoryRepo;
    private final IMenuItemRepo menuItemRepo;

    public MenuCategoryService(IMenuCategoryRepo categoryRepo, IMenuItemRepo menuItemRepo) {
        this.categoryRepo = categoryRepo;
        this.menuItemRepo = menuItemRepo;
    }

    @Transactional
    public CategoryResponseDto createCategory(CreateCategoryDto dto) {
        String name = dto.categoryName.trim();
        if (categoryRepo.existsByCategoryName(name)) {
            throw new ConflictException("A category named '" + name + "' already exists");
        }
        MenuCategory category = new MenuCategory();
        category.categoryName = name;
        category.description = TextUtil.clean(dto.description);
        category.isActive = true;
        return DtoMapper.toCategoryDto(categoryRepo.save(category));
    }

    /** Managers see all categories (optionally filtered). Waiters and chefs only see active ones. */
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> listCategories(AuthUser user, Boolean isActive) {
        Boolean filter = Role.MANAGER.equals(user.role()) ? isActive : Boolean.TRUE;
        return categoryRepo.findAll(Sort.by("categoryName")).stream()
                .filter(category -> filter == null || filter.equals(category.isActive))
                .map(DtoMapper::toCategoryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDto getCategory(Long id, AuthUser user) {
        MenuCategory category = findCategory(id);
        if (!Role.MANAGER.equals(user.role()) && !Boolean.TRUE.equals(category.isActive)) {
            throw new NotFoundException("Category not found with id " + id);
        }
        return DtoMapper.toCategoryDto(category);
    }

    @Transactional
    public CategoryResponseDto updateCategory(Long id, UpdateCategoryDto dto) {
        MenuCategory category = findCategory(id);
        String name = dto.categoryName.trim();
        if (categoryRepo.existsByCategoryNameAndCategoryIdNot(name, id)) {
            throw new ConflictException("A category named '" + name + "' already exists");
        }
        category.categoryName = name;
        category.description = TextUtil.clean(dto.description);
        return DtoMapper.toCategoryDto(categoryRepo.save(category));
    }

    @Transactional
    public CategoryResponseDto updateStatus(Long id, UpdateCategoryStatusDto dto) {
        MenuCategory category = findCategory(id);
        category.isActive = dto.isActive;
        return DtoMapper.toCategoryDto(categoryRepo.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        MenuCategory category = findCategory(id);
        if (menuItemRepo.existsByCategory_CategoryId(id)) {
            throw new ConflictException("Category '" + category.categoryName
                    + "' still has menu items. Deactivate it instead, or remove its items first.");
        }
        categoryRepo.delete(category);
    }

    private MenuCategory findCategory(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found with id " + id));
    }
}
