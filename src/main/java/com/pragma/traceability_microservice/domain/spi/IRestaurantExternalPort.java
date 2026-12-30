package com.pragma.traceability_microservice.domain.spi;

import java.util.Optional;

public interface IRestaurantExternalPort {

    Optional<Long> findOwnerIdByRestaurantId(Long restaurantId);
}