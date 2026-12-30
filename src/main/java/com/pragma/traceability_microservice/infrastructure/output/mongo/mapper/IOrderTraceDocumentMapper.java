package com.pragma.traceability_microservice.infrastructure.output.mongo.mapper;

import com.pragma.traceability_microservice.domain.model.OrderTrace;
import com.pragma.traceability_microservice.infrastructure.output.mongo.document.OrderTraceDocument;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IOrderTraceDocumentMapper {

    OrderTraceDocument toDocument(OrderTrace orderTrace);

    OrderTrace toOrderTrace(OrderTraceDocument orderTraceDocument);
}