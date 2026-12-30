package com.pragma.traceability_microservice.application.dto.response;

import com.pragma.traceability_microservice.domain.model.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class OrderTraceResponseDto {

    private Long orderId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private LocalDateTime changedAt;
    private Long employeeId;
}