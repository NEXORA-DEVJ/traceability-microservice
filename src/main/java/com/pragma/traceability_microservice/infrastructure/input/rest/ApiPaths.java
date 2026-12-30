package com.pragma.traceability_microservice.infrastructure.input.rest;

public final class ApiPaths {

    private static final String API_V1 = "/api/v1";

    public static final String TRACES = API_V1 + "/traces";
    public static final String ORDER_SEGMENT = "/orders/{orderId}";
    public static final String ORDER_TRACES = TRACES + ORDER_SEGMENT;
    public static final String EFFICIENCY_SEGMENT = "/restaurants/{restaurantId}/efficiency";
    public static final String RESTAURANT_EFFICIENCY = TRACES + EFFICIENCY_SEGMENT;

    private ApiPaths() {
        throw new IllegalStateException("Utility class");
    }
}