package com.pragma.traceability_microservice.application.handler;

import com.pragma.traceability_microservice.application.dto.response.RestaurantEfficiencyResponseDto;

public interface IRestaurantEfficiencyHandler {

    RestaurantEfficiencyResponseDto findEfficiencyOfRestaurant(Long restaurantId);
}