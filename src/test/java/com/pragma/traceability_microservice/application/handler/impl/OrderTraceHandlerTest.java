package com.pragma.traceability_microservice.application.handler.impl;

import com.pragma.traceability_microservice.application.dto.request.RegisterOrderTraceRequestDto;
import com.pragma.traceability_microservice.application.dto.response.OrderTraceResponseDto;
import com.pragma.traceability_microservice.application.mapper.IOrderTraceRequestMapper;
import com.pragma.traceability_microservice.application.mapper.IOrderTraceResponseMapper;
import com.pragma.traceability_microservice.domain.api.IOrderTraceServicePort;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderTraceHandlerTest {

    private static final Long ORDER_ID = 30L;
    private static final LocalDateTime CHANGED_AT = LocalDateTime.of(2026, 12, 28, 12, 30);

    @Mock
    private IOrderTraceServicePort orderTraceServicePort;

    private OrderTraceHandler orderTraceHandler;

    @BeforeEach
    void setUp() {

        orderTraceHandler = new OrderTraceHandler(
                orderTraceServicePort,
                Mappers.getMapper(IOrderTraceRequestMapper.class),
                Mappers.getMapper(IOrderTraceResponseMapper.class));
    }

    @Test
    void shouldRegisterTraceWithTheRequestedData() {

        RegisterOrderTraceRequestDto requestDto = new RegisterOrderTraceRequestDto();
        requestDto.setOrderId(ORDER_ID);
        requestDto.setClientId(9L);
        requestDto.setRestaurantId(5L);
        requestDto.setPreviousStatus(OrderStatus.PENDING);
        requestDto.setNewStatus(OrderStatus.IN_PREPARATION);

        orderTraceHandler.registerTrace(requestDto);

        ArgumentCaptor<OrderTrace> traceCaptor = ArgumentCaptor.forClass(OrderTrace.class);
        verify(orderTraceServicePort).registerTrace(traceCaptor.capture());
        OrderTrace registeredTrace = traceCaptor.getValue();
        assertEquals(ORDER_ID, registeredTrace.getOrderId());
        assertEquals(9L, registeredTrace.getClientId());
        assertEquals(5L, registeredTrace.getRestaurantId());
        assertEquals(OrderStatus.PENDING, registeredTrace.getPreviousStatus());
        assertEquals(OrderStatus.IN_PREPARATION, registeredTrace.getNewStatus());
    }

    @Test
    void shouldReturnTracesAsResponse() {

        OrderTrace orderTrace = new OrderTrace();
        orderTrace.setOrderId(ORDER_ID);
        orderTrace.setPreviousStatus(OrderStatus.PENDING);
        orderTrace.setNewStatus(OrderStatus.IN_PREPARATION);
        orderTrace.setChangedAt(CHANGED_AT);
        orderTrace.setEmployeeId(20L);
        when(orderTraceServicePort.findTracesOfOrder(ORDER_ID)).thenReturn(List.of(orderTrace));

        List<OrderTraceResponseDto> response = orderTraceHandler.findTracesOfOrder(ORDER_ID);

        assertEquals(1, response.size());
        assertEquals(ORDER_ID, response.getFirst().getOrderId());
        assertEquals(OrderStatus.PENDING, response.getFirst().getPreviousStatus());
        assertEquals(OrderStatus.IN_PREPARATION, response.getFirst().getNewStatus());
        assertEquals(CHANGED_AT, response.getFirst().getChangedAt());
        assertEquals(20L, response.getFirst().getEmployeeId());
    }
}