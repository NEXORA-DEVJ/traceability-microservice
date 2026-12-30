package com.pragma.traceability_microservice.application.handler.impl;

import com.pragma.traceability_microservice.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.mapper.IRestaurantEfficiencyResponseMapper;
import com.pragma.traceability_microservice.domain.api.IRestaurantEfficiencyServicePort;
import com.pragma.traceability_microservice.domain.model.EmployeeEfficiency;
import com.pragma.traceability_microservice.domain.model.OrderEfficiency;
import com.pragma.traceability_microservice.domain.model.RestaurantEfficiency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEfficiencyHandlerTest {

    private static final Long RESTAURANT_ID = 5L;
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 28, 12, 0);

    @Mock
    private IRestaurantEfficiencyServicePort restaurantEfficiencyServicePort;

    @Test
    void shouldReturnEfficiencyWithTimesInSeconds() {

        RestaurantEfficiencyHandler restaurantEfficiencyHandler = new RestaurantEfficiencyHandler(
                restaurantEfficiencyServicePort, Mappers.getMapper(IRestaurantEfficiencyResponseMapper.class));
        when(restaurantEfficiencyServicePort.findEfficiencyOfRestaurant(RESTAURANT_ID))
                .thenReturn(new RestaurantEfficiency(
                        RESTAURANT_ID,
                        List.of(new OrderEfficiency(30L, 20L, CREATED_AT, CREATED_AT.plusMinutes(30),
                                Duration.ofMinutes(30), Duration.ofMinutes(25))),
                        List.of(new EmployeeEfficiency(20L, 1, Duration.ofMinutes(25)))));

        RestaurantEfficiencyResponseDto response = restaurantEfficiencyHandler.findEfficiencyOfRestaurant(RESTAURANT_ID);

        assertEquals(RESTAURANT_ID, response.getRestaurantId());
        assertEquals(30L, response.getOrders().getFirst().getOrderId());
        assertEquals(20L, response.getOrders().getFirst().getEmployeeId());
        assertEquals(CREATED_AT, response.getOrders().getFirst().getCreatedAt());
        assertEquals(CREATED_AT.plusMinutes(30), response.getOrders().getFirst().getDeliveredAt());
        assertEquals(1800L, response.getOrders().getFirst().getTotalTimeInSeconds());
        assertEquals(20L, response.getEmployeeRanking().getFirst().getEmployeeId());
        assertEquals(1, response.getEmployeeRanking().getFirst().getDeliveredOrders());
        assertEquals(1500L, response.getEmployeeRanking().getFirst().getAverageAttentionTimeInSeconds());
    }
}