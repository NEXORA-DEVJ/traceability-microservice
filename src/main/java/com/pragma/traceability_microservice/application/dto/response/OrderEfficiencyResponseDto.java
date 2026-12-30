package com.pragma.traceability_microservice.application.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class OrderEfficiencyResponseDto {

    private Long orderId;
    private Long employeeId;
    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;
    private Long totalTimeInSeconds;
}