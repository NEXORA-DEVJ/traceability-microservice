package com.pragma.traceability_microservice.application.handler;

import com.pragma.traceability_microservice.application.dto.request.RegisterOrderTraceRequestDto;
import com.pragma.traceability_microservice.application.dto.response.OrderTraceResponseDto;

import java.util.List;

public interface IOrderTraceHandler {

    void registerTrace(RegisterOrderTraceRequestDto registerOrderTraceRequestDto);

    List<OrderTraceResponseDto> findTracesOfOrder(Long orderId);
}