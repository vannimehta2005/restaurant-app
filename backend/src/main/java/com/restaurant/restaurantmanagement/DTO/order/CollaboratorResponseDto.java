package com.restaurant.restaurantmanagement.DTO.order;

import java.time.LocalDateTime;

public class CollaboratorResponseDto {
    public Long collaboratorId;
    public Long orderId;
    public Long userId;
    public String fullName;
    public Long addedById;
    public String addedByName;
    public LocalDateTime addedAt;
}
