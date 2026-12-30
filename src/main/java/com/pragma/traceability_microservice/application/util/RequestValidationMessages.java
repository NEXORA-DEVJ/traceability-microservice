package com.pragma.traceability_microservice.application.util;

public final class RequestValidationMessages {

    private static final String REQUIRED_SUFFIX = " is required";

    public static final String ORDER_ID_REQUIRED = "Order id" + REQUIRED_SUFFIX;
    public static final String CLIENT_ID_REQUIRED = "Client id" + REQUIRED_SUFFIX;
    public static final String RESTAURANT_ID_REQUIRED = "Restaurant id" + REQUIRED_SUFFIX;
    public static final String NEW_STATUS_REQUIRED = "New status" + REQUIRED_SUFFIX;

    private RequestValidationMessages() {
        throw new IllegalStateException("Utility class");
    }
}