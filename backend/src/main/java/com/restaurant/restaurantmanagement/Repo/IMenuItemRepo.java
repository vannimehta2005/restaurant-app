package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IMenuItemRepo extends JpaRepository<MenuItem, Long> {

    // all items in a category
    List<MenuItem> findByCategory_CategoryId(Long categoryId);

    // does this category still have items (blocks deleting the category)
    boolean existsByCategory_CategoryId(Long categoryId);

    // items currently available / unavailable
    List<MenuItem> findByIsAvailable(Boolean isAvailable);

    // available items inside one category
    List<MenuItem> findByCategory_CategoryIdAndIsAvailable(Long categoryId, Boolean isAvailable);

    // what waiters and chefs see: available items whose category is active
    List<MenuItem> findByIsAvailableAndCategory_IsActive(Boolean isAvailable, Boolean categoryActive);

    List<MenuItem> findByCategory_CategoryIdAndIsAvailableAndCategory_IsActive(
            Long categoryId, Boolean isAvailable, Boolean categoryActive);

    // search by name (partial, ignores upper/lower case)
    List<MenuItem> findByItemNameContainingIgnoreCase(String itemName);
}
