package com.pragma.traceability_microservice.application.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeEfficiencyResponseDto {

    private Long employeeId;
    private Integer deliveredOrders;
    private Long averageAttentionTimeInSeconds;
}