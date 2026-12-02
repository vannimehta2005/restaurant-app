package com.restaurant.restaurantmanagement.DTO.order;

import java.time.LocalDateTime;

/** One line of an order's history. */
public class OrderEventResponseDto {
    public Long eventId;
    public String eventType;
    public String oldValue;
    public String newValue;
    public String eventDescription;
    public Long performedById;
    public String performedByName;
    public LocalDateTime eventTime;
}
