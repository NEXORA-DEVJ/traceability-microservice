package com.pragma.traceability_microservice.infrastructure.configuration;

import com.pragma.traceability_microservice.domain.api.IOrderTraceServicePort;
import com.pragma.traceability_microservice.domain.api.IRestaurantEfficiencyServicePort;
import com.pragma.traceability_microservice.domain.spi.IAuthenticatedUserPort;
import com.pragma.traceability_microservice.domain.spi.IOrderTracePersistencePort;
import com.pragma.traceability_microservice.domain.spi.IRestaurantExternalPort;
import com.pragma.traceability_microservice.domain.usecase.OrderTraceUseCase;
import com.pragma.traceability_microservice.domain.usecase.RestaurantEfficiencyUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public IOrderTraceServicePort orderTraceServicePort(
            IOrderTracePersistencePort orderTracePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {

        return new OrderTraceUseCase(orderTracePersistencePort, authenticatedUserPort);
    }

    @Bean
    public IRestaurantEfficiencyServicePort restaurantEfficiencyServicePort(
            IOrderTracePersistencePort orderTracePersistencePort,
            IRestaurantExternalPort restaurantExternalPort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {

        return new RestaurantEfficiencyUseCase(
                orderTracePersistencePort, restaurantExternalPort, authenticatedUserPort);
    }
}