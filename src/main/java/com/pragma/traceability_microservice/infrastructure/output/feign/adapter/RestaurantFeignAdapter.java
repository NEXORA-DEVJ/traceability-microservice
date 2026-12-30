package com.pragma.traceability_microservice.infrastructure.output.feign.adapter;

import com.pragma.traceability_microservice.domain.exception.ExternalServiceException;
import com.pragma.traceability_microservice.domain.spi.IRestaurantExternalPort;
import com.pragma.traceability_microservice.infrastructure.output.feign.client.IFoodCourtFeignClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantFeignAdapter implements IRestaurantExternalPort {

    private static final String COMMUNICATION_ERROR_LOG_MESSAGE =
            "Error communicating with food court microservice for restaurant id {}";
    private static final String FOOD_COURT_SERVICE_UNAVAILABLE_MESSAGE = "Error communicating with food court service";

    private final IFoodCourtFeignClient foodCourtFeignClient;

    @Override
    public Optional<Long> findOwnerIdByRestaurantId(Long restaurantId) {

        try {

            return Optional.of(foodCourtFeignClient.findRestaurantById(restaurantId).ownerId());

        } catch (FeignException.NotFound exception) {

            return Optional.empty();

        } catch (FeignException exception) {

            log.error(COMMUNICATION_ERROR_LOG_MESSAGE, restaurantId, exception);
            throw new ExternalServiceException(FOOD_COURT_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }
}