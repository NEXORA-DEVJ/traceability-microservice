package com.pragma.traceability_microservice.domain.spi;

import com.pragma.traceability_microservice.domain.model.OrderTrace;

import java.util.List;

public interface IOrderTracePersistencePort {

    void saveTrace(OrderTrace orderTrace);

    List<OrderTrace> findByOrderIdInChronologicalOrder(Long orderId);

    List<OrderTrace> findByRestaurantIdInChronologicalOrder(Long restaurantId);
}