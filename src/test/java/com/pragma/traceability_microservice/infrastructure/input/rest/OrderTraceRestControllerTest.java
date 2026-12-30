package com.pragma.traceability_microservice.infrastructure.input.rest;

import com.pragma.traceability_microservice.application.dto.request.RegisterOrderTraceRequestDto;
import com.pragma.traceability_microservice.application.dto.response.OrderTraceResponseDto;
import com.pragma.traceability_microservice.application.handler.IOrderTraceHandler;
import com.pragma.traceability_microservice.domain.exception.NotOrderClientException;
import com.pragma.traceability_microservice.domain.exception.OrderTraceNotFoundException;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OrderTraceRestControllerTest {

    private static final String TRACES_URL = "/api/v1/traces";
    private static final String ORDER_TRACES_URL = "/api/v1/traces/orders/{orderId}";
    private static final Long ORDER_ID = 30L;
    private static final String TRACE_BODY = """
            {"orderId": 30, "clientId": 9, "restaurantId": 5, "previousStatus": "PENDING", "newStatus": "IN_PREPARATION"}
            """;

    @Mock
    private IOrderTraceHandler orderTraceHandler;

    @InjectMocks
    private OrderTraceRestController orderTraceRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(orderTraceRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    @Test
    void shouldReturnCreatedWhenTraceIsRegistered() throws Exception {

        mockMvc.perform(post(TRACES_URL).contentType(MediaType.APPLICATION_JSON).content(TRACE_BODY))
                .andExpect(status().isCreated());

        verify(orderTraceHandler).registerTrace(any(RegisterOrderTraceRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenOrderIdIsMissing() throws Exception {

        mockMvc.perform(post(TRACES_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clientId\": 9, \"restaurantId\": 5, \"newStatus\": \"PENDING\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("orderId: Order id is required"));

        verifyNoInteractions(orderTraceHandler);
    }

    @Test
    void shouldReturnBadRequestWhenStatusDoesNotExist() throws Exception {

        mockMvc.perform(post(TRACES_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRACE_BODY.replace("IN_PREPARATION", "COOKING")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed JSON request or invalid field format"));

        verifyNoInteractions(orderTraceHandler);
    }

    @Test
    void shouldReturnOkWithTracesInChronologicalOrder() throws Exception {

        when(orderTraceHandler.findTracesOfOrder(ORDER_ID)).thenReturn(List.of(
                buildResponse(null, OrderStatus.PENDING, null),
                buildResponse(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, 20L)));

        mockMvc.perform(get(ORDER_TRACES_URL, ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].newStatus").value("PENDING"))
                .andExpect(jsonPath("$[1].previousStatus").value("PENDING"))
                .andExpect(jsonPath("$[1].newStatus").value("IN_PREPARATION"))
                .andExpect(jsonPath("$[1].employeeId").value(20))
                .andExpect(jsonPath("$[1].changedAt").exists());
    }

    @Test
    void shouldReturnForbiddenWhenOrderBelongsToAnotherClient() throws Exception {

        when(orderTraceHandler.findTracesOfOrder(ORDER_ID))
                .thenThrow(new NotOrderClientException("Order belongs to another client"));

        mockMvc.perform(get(ORDER_TRACES_URL, ORDER_ID))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Order belongs to another client"));
    }

    @Test
    void shouldReturnNotFoundWhenOrderHasNoTraces() throws Exception {

        when(orderTraceHandler.findTracesOfOrder(ORDER_ID))
                .thenThrow(new OrderTraceNotFoundException("There are no status changes for the order with id 30"));

        mockMvc.perform(get(ORDER_TRACES_URL, ORDER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("There are no status changes for the order with id 30"));
    }

    @Test
    void shouldReturnBadRequestWhenOrderIdIsNotANumber() throws Exception {

        mockMvc.perform(get(ORDER_TRACES_URL, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid path or query parameter format"));
    }

    private OrderTraceResponseDto buildResponse(OrderStatus previousStatus, OrderStatus newStatus, Long employeeId) {

        OrderTraceResponseDto responseDto = new OrderTraceResponseDto();
        responseDto.setOrderId(ORDER_ID);
        responseDto.setPreviousStatus(previousStatus);
        responseDto.setNewStatus(newStatus);
        responseDto.setChangedAt(LocalDateTime.of(2026, 12, 28, 12, 30));
        responseDto.setEmployeeId(employeeId);
        return responseDto;
    }
}