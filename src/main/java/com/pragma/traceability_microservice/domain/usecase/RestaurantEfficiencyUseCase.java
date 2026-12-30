package com.pragma.traceability_microservice.domain.usecase;

import com.pragma.traceability_microservice.domain.api.IRestaurantEfficiencyServicePort;
import com.pragma.traceability_microservice.domain.exception.InvalidRestaurantIdException;
import com.pragma.traceability_microservice.domain.exception.NotRestaurantOwnerException;
import com.pragma.traceability_microservice.domain.exception.RestaurantNotFoundException;
import com.pragma.traceability_microservice.domain.model.OrderEfficiency;
import com.pragma.traceability_microservice.domain.model.RestaurantEfficiency;
import com.pragma.traceability_microservice.domain.spi.IAuthenticatedUserPort;
import com.pragma.traceability_microservice.domain.spi.IOrderTracePersistencePort;
import com.pragma.traceability_microservice.domain.spi.IRestaurantExternalPort;
import com.pragma.traceability_microservice.domain.util.DomainMessages;
import com.pragma.traceability_microservice.domain.util.FieldName;

import java.util.List;

public class RestaurantEfficiencyUseCase implements IRestaurantEfficiencyServicePort {

    private final IOrderTracePersistencePort orderTracePersistencePort;
    private final IRestaurantExternalPort restaurantExternalPort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final EfficiencyCalculator efficiencyCalculator;

    public RestaurantEfficiencyUseCase(
            IOrderTracePersistencePort orderTracePersistencePort,
            IRestaurantExternalPort restaurantExternalPort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.orderTracePersistencePort = orderTracePersistencePort;
        this.restaurantExternalPort = restaurantExternalPort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.efficiencyCalculator = new EfficiencyCalculator();
    }

    @Override
    public RestaurantEfficiency findEfficiencyOfRestaurant(Long restaurantId) {

        validateRestaurantId(restaurantId);
        validateRestaurantOwnership(restaurantId);

        List<OrderEfficiency> deliveredOrders = efficiencyCalculator.calculateDeliveredOrders(
                orderTracePersistencePort.findByRestaurantIdInChronologicalOrder(restaurantId));

        return new RestaurantEfficiency(
                restaurantId, deliveredOrders, efficiencyCalculator.rankEmployees(deliveredOrders));
    }

    private void validateRestaurantId(Long restaurantId) {

        if (restaurantId == null || restaurantId <= 0) {

            throw new InvalidRestaurantIdException(DomainMessages.positiveField(FieldName.RESTAURANT_ID));
        }
    }

    private void validateRestaurantOwnership(Long restaurantId) {

        Long ownerId = restaurantExternalPort.findOwnerIdByRestaurantId(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(DomainMessages.restaurantNotFound(restaurantId)));

        if (!authenticatedUserPort.getAuthenticatedUser().id().equals(ownerId)) {

            throw new NotRestaurantOwnerException(DomainMessages.NOT_RESTAURANT_OWNER);
        }
    }
}