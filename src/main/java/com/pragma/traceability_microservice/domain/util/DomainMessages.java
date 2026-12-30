package com.pragma.traceability_microservice.domain.util;

public final class DomainMessages {

    public static final String TRACE_DATA_NULL = "Order trace data must not be null";
    public static final String NOT_ORDER_CLIENT = "Order belongs to another client";
    public static final String NOT_RESTAURANT_OWNER = "Only the owner of the restaurant can see its efficiency";

    private static final String REQUIRED_FIELD = "%s is required";
    private static final String POSITIVE_FIELD = "%s must be a positive number";
    private static final String TRACES_NOT_FOUND = "There are no status changes for the order with id %d";
    private static final String RESTAURANT_NOT_FOUND = "Restaurant with id %d was not found";

    private DomainMessages() {
        throw new IllegalStateException("Utility class");
    }

    public static String requiredField(FieldName field) {
        return String.format(REQUIRED_FIELD, field.getLabel());
    }

    public static String positiveField(FieldName field) {
        return String.format(POSITIVE_FIELD, field.getLabel());
    }

    public static String tracesNotFound(Long orderId) {
        return String.format(TRACES_NOT_FOUND, orderId);
    }

    public static String restaurantNotFound(Long restaurantId) {
        return String.format(RESTAURANT_NOT_FOUND, restaurantId);
    }
}