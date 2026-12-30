package com.pragma.traceability_microservice.domain.util;

public enum FieldName {

    ORDER_ID("Order id"),
    CLIENT_ID("Client id"),
    RESTAURANT_ID("Restaurant id"),
    PREVIOUS_STATUS("Previous status"),
    NEW_STATUS("New status");

    private final String label;

    FieldName(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}