package com.pragma.traceability_microservice.infrastructure.input.rest;

import com.pragma.traceability_microservice.application.dto.response.EmployeeEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.handler.IRestaurantEfficiencyHandler;
import com.pragma.traceability_microservice.domain.exception.DomainException;
import com.pragma.traceability_microservice.domain.exception.ExternalServiceException;
import com.pragma.traceability_microservice.domain.exception.NotRestaurantOwnerException;
import com.pragma.traceability_microservice.domain.exception.RestaurantNotFoundException;
import com.pragma.traceability_microservice.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.stream.Stream;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestaurantEfficiencyRestControllerTest {

    private static final String RESTAURANT_EFFICIENCY_URL = "/api/v1/traces/restaurants/{restaurantId}/efficiency";
    private static final Long RESTAURANT_ID = 5L;
    private static final String ERROR_MESSAGE = "Domain error message";

    @Mock
    private IRestaurantEfficiencyHandler restaurantEfficiencyHandler;

    @InjectMocks
    private RestaurantEfficiencyRestController restaurantEfficiencyRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(restaurantEfficiencyRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    @Test
    void shouldReturnOkWithOrdersAndRanking() throws Exception {

        when(restaurantEfficiencyHandler.findEfficiencyOfRestaurant(RESTAURANT_ID)).thenReturn(buildResponse());

        mockMvc.perform(get(RESTAURANT_EFFICIENCY_URL, RESTAURANT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurantId").value(5))
                .andExpect(jsonPath("$.orders[0].orderId").value(30))
                .andExpect(jsonPath("$.orders[0].totalTimeInSeconds").value(1800))
                .andExpect(jsonPath("$.employeeRanking[0].employeeId").value(20))
                .andExpect(jsonPath("$.employeeRanking[0].averageAttentionTimeInSeconds").value(1500));
    }

    @ParameterizedTest
    @MethodSource("domainErrors")
    void shouldTranslateDomainErrors(DomainException domainError, int expectedStatus) throws Exception {

        when(restaurantEfficiencyHandler.findEfficiencyOfRestaurant(RESTAURANT_ID)).thenThrow(domainError);

        mockMvc.perform(get(RESTAURANT_EFFICIENCY_URL, RESTAURANT_ID))
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.message").value(ERROR_MESSAGE));
    }

    @Test
    void shouldReturnBadRequestWhenRestaurantIdIsNotANumber() throws Exception {

        mockMvc.perform(get(RESTAURANT_EFFICIENCY_URL, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid path or query parameter format"));
    }

    private static Stream<Arguments> domainErrors() {

        return Stream.of(
                Arguments.of(new NotRestaurantOwnerException(ERROR_MESSAGE), 403),
                Arguments.of(new RestaurantNotFoundException(ERROR_MESSAGE), 404),
                Arguments.of(new ExternalServiceException(ERROR_MESSAGE), 503));
    }

    private RestaurantEfficiencyResponseDto buildResponse() {

        OrderEfficiencyResponseDto order = new OrderEfficiencyResponseDto();
        order.setOrderId(30L);
        order.setTotalTimeInSeconds(1800L);
        EmployeeEfficiencyResponseDto employee = new EmployeeEfficiencyResponseDto();
        employee.setEmployeeId(20L);
        employee.setAverageAttentionTimeInSeconds(1500L);
        RestaurantEfficiencyResponseDto response = new RestaurantEfficiencyResponseDto();
        response.setRestaurantId(RESTAURANT_ID);
        response.setOrders(List.of(order));
        response.setEmployeeRanking(List.of(employee));
        return response;
    }
}