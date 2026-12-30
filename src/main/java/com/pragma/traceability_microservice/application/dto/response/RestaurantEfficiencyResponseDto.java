package com.pragma.traceability_microservice.application.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RestaurantEfficiencyResponseDto {

    private Long restaurantId;
    private List<OrderEfficiencyResponseDto> orders;
    private List<EmployeeEfficiencyResponseDto> employeeRanking;
}