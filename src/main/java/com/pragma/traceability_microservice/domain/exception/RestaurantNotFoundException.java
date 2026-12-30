package com.pragma.traceability_microservice.domain.exception;

public class RestaurantNotFoundException extends ResourceNotFoundException {

    public RestaurantNotFoundException(String message) {
        super(message);
    }
}