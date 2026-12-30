package com.pragma.traceability_microservice.domain.exception;

public class NotRestaurantOwnerException extends ForbiddenOperationException {

    public NotRestaurantOwnerException(String message) {
        super(message);
    }
}