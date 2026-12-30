package com.pragma.traceability_microservice.domain.exception;

public class OrderTraceNotFoundException extends ResourceNotFoundException {

    public OrderTraceNotFoundException(String message) {
        super(message);
    }
}