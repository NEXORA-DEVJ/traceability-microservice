package com.pragma.traceability_microservice.application.handler.impl;

import com.pragma.traceability_microservice.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.handler.IRestaurantEfficiencyHandler;
import com.pragma.traceability_microservice.application.mapper.IRestaurantEfficiencyResponseMapper;
import com.pragma.traceability_microservice.domain.api.IRestaurantEfficiencyServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantEfficiencyHandler implements IRestaurantEfficiencyHandler {

    private final IRestaurantEfficiencyServicePort restaurantEfficiencyServicePort;
    private final IRestaurantEfficiencyResponseMapper restaurantEfficiencyResponseMapper;

    @Override
    public RestaurantEfficiencyResponseDto findEfficiencyOfRestaurant(Long restaurantId) {

        return restaurantEfficiencyResponseMapper.toResponseDto(
                restaurantEfficiencyServicePort.findEfficiencyOfRestaurant(restaurantId));
    }
}