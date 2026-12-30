package com.pragma.traceability_microservice.domain.exception;

public class InvalidRestaurantIdException extends InvalidDataException {

    public InvalidRestaurantIdException(String message) {
        super(message);
    }
}