package com.pragma.traceability_microservice.domain.model;

import java.util.List;

public record RestaurantEfficiency(
        Long restaurantId,
        List<OrderEfficiency> orders,
        List<EmployeeEfficiency> employeeRanking
) {
}