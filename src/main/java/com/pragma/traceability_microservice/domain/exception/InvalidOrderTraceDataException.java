package com.pragma.traceability_microservice.domain.exception;

public class InvalidOrderTraceDataException extends InvalidDataException {

    public InvalidOrderTraceDataException(String message) {
        super(message);
    }
}