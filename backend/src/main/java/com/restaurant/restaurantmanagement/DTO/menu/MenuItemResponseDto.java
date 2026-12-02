package com.restaurant.restaurantmanagement.DTO.menu;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MenuItemResponseDto {
    public Long itemId;
    public Long categoryId;
    public String categoryName;
    public String itemName;
    public String description;
    public BigDecimal price;
    public Boolean isAvailable;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
