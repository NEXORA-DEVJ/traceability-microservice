package com.pragma.traceability_microservice.application.mapper;

import com.pragma.traceability_microservice.application.dto.response.EmployeeEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.traceability_microservice.domain.model.EmployeeEfficiency;
import com.pragma.traceability_microservice.domain.model.OrderEfficiency;
import com.pragma.traceability_microservice.domain.model.RestaurantEfficiency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.time.Duration;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IRestaurantEfficiencyResponseMapper {

    RestaurantEfficiencyResponseDto toResponseDto(RestaurantEfficiency restaurantEfficiency);

    @Mapping(target = "totalTimeInSeconds", source = "totalTime")
    OrderEfficiencyResponseDto toOrderResponseDto(OrderEfficiency orderEfficiency);

    @Mapping(target = "averageAttentionTimeInSeconds", source = "averageAttentionTime")
    EmployeeEfficiencyResponseDto toEmployeeResponseDto(EmployeeEfficiency employeeEfficiency);

    default Long toSeconds(Duration duration) {
        return duration.toSeconds();
    }
}