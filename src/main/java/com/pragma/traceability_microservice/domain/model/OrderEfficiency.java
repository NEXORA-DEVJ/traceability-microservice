package com.pragma.traceability_microservice.domain.model;

import java.time.Duration;
import java.time.LocalDateTime;

public record OrderEfficiency(
        Long orderId,
        Long employeeId,
        LocalDateTime createdAt,
        LocalDateTime deliveredAt,
        Duration totalTime,
        Duration attentionTime
) {
}