package com.restaurant.restaurantmanagement.DTO.common;

/** Simple { "message": "..." } response, used for DELETE endpoints. */
public class MessageResponseDto {
    public String message;

    public MessageResponseDto() {
    }

    public MessageResponseDto(String message) {
        this.message = message;
    }
}
