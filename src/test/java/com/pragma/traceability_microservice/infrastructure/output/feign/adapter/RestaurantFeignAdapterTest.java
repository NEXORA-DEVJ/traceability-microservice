package com.pragma.traceability_microservice.infrastructure.output.feign.adapter;

import com.pragma.traceability_microservice.domain.exception.ExternalServiceException;
import com.pragma.traceability_microservice.infrastructure.output.feign.client.IFoodCourtFeignClient;
import com.pragma.traceability_microservice.infrastructure.output.feign.dto.RestaurantFeignResponseDto;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantFeignAdapterTest {

    private static final Long RESTAURANT_ID = 5L;
    private static final Long OWNER_ID = 2L;
    private static final Request REQUEST = Request.create(Request.HttpMethod.GET, "/api/v1/restaurants/5",
            Collections.emptyMap(), new byte[0], StandardCharsets.UTF_8, null);

    @Mock
    private IFoodCourtFeignClient foodCourtFeignClient;

    @InjectMocks
    private RestaurantFeignAdapter restaurantFeignAdapter;

    @Test
    void shouldReturnOwnerOfTheRestaurant() {

        when(foodCourtFeignClient.findRestaurantById(RESTAURANT_ID)).thenReturn(new RestaurantFeignResponseDto(OWNER_ID));

        assertEquals(Optional.of(OWNER_ID), restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID));
    }

    @Test
    void shouldReturnEmptyWhenRestaurantDoesNotExist() {

        when(foodCourtFeignClient.findRestaurantById(RESTAURANT_ID)).thenThrow(
                new FeignException.NotFound("Not found", REQUEST, new byte[0], Collections.emptyMap()));

        assertEquals(Optional.empty(), restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID));
    }

    @Test
    void shouldThrowExternalServiceExceptionWhenFoodCourtFails() {

        when(foodCourtFeignClient.findRestaurantById(RESTAURANT_ID)).thenThrow(
                new FeignException.InternalServerError("Error", REQUEST, new byte[0], Collections.emptyMap()));

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID)
        );

        assertEquals("Error communicating with food court service", exception.getMessage());
    }
}