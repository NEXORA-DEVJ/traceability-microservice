package com.pragma.traceability_microservice.application.mapper;

import com.pragma.traceability_microservice.application.dto.response.OrderTraceResponseDto;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IOrderTraceResponseMapper {

    OrderTraceResponseDto toResponseDto(OrderTrace orderTrace);

    List<OrderTraceResponseDto> toResponseDtoList(List<OrderTrace> orderTraces);
}