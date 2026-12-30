package com.pragma.traceability_microservice.application.handler.impl;

import com.pragma.traceability_microservice.application.dto.request.RegisterOrderTraceRequestDto;
import com.pragma.traceability_microservice.application.dto.response.OrderTraceResponseDto;
import com.pragma.traceability_microservice.application.handler.IOrderTraceHandler;
import com.pragma.traceability_microservice.application.mapper.IOrderTraceRequestMapper;
import com.pragma.traceability_microservice.application.mapper.IOrderTraceResponseMapper;
import com.pragma.traceability_microservice.domain.api.IOrderTraceServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderTraceHandler implements IOrderTraceHandler {

    private final IOrderTraceServicePort orderTraceServicePort;
    private final IOrderTraceRequestMapper orderTraceRequestMapper;
    private final IOrderTraceResponseMapper orderTraceResponseMapper;

    @Override
    public void registerTrace(RegisterOrderTraceRequestDto registerOrderTraceRequestDto) {

        orderTraceServicePort.registerTrace(orderTraceRequestMapper.toOrderTrace(registerOrderTraceRequestDto));
    }

    @Override
    public List<OrderTraceResponseDto> findTracesOfOrder(Long orderId) {

        return orderTraceResponseMapper.toResponseDtoList(orderTraceServicePort.findTracesOfOrder(orderId));
    }
}