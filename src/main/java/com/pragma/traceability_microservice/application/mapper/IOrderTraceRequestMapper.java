package com.pragma.traceability_microservice.application.mapper;

import com.pragma.traceability_microservice.application.dto.request.RegisterOrderTraceRequestDto;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IOrderTraceRequestMapper {

    OrderTrace toOrderTrace(RegisterOrderTraceRequestDto registerOrderTraceRequestDto);
}