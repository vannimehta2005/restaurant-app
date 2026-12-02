package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IMenuCategoryRepo extends JpaRepository<MenuCategory, Long> {

    Optional<MenuCategory> findByCategoryName(String categoryName);

    boolean existsByCategoryName(String categoryName);

    // same check, but ignoring the category being edited
    boolean existsByCategoryNameAndCategoryIdNot(String categoryName, Long categoryId);

    // only active / inactive categories
    List<MenuCategory> findByIsActive(Boolean isActive);
}
