package com.restaurant.restaurantmanagement.DTO.user;

/** Just an id and a name, so a waiter can pick another waiter as a collaborator (no email/phone). */
public class WaiterOptionDto {
    public Long userId;
    public String fullName;

    public WaiterOptionDto() {
    }

    public WaiterOptionDto(Long userId, String fullName) {
        this.userId = userId;
        this.fullName = fullName;
    }
}
