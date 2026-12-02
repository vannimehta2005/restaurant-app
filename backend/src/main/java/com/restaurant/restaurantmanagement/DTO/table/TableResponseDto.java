package com.restaurant.restaurantmanagement.DTO.table;

import java.time.LocalDateTime;

public class TableResponseDto {
    public Long tableId;
    public String tableNumber;
    public Integer capacity;
    public String tableStatus;
    public LocalDateTime createdAt;
}
