package com.restaurant.restaurantmanagement.Exceptions;

import org.springframework.http.HttpStatus;

/** 409 - the request is valid but clashes with the current state of the data. */
public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
