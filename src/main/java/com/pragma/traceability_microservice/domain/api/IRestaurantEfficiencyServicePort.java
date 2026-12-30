package com.pragma.traceability_microservice.domain.api;

import com.pragma.traceability_microservice.domain.model.RestaurantEfficiency;

public interface IRestaurantEfficiencyServicePort {

    RestaurantEfficiency findEfficiencyOfRestaurant(Long restaurantId);
}