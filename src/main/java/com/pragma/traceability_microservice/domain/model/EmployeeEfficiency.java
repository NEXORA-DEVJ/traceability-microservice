package com.pragma.traceability_microservice.domain.model;

import java.time.Duration;

public record EmployeeEfficiency(Long employeeId, int deliveredOrders, Duration averageAttentionTime) {
}