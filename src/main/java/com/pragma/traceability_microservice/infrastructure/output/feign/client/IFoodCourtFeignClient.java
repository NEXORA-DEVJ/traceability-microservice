package com.pragma.traceability_microservice.infrastructure.output.feign.client;

import com.pragma.traceability_microservice.infrastructure.output.feign.dto.RestaurantFeignResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "food-court-microservice", url = "${external.food-court-service.url}")
public interface IFoodCourtFeignClient {

    @GetMapping("/api/v1/restaurants/{id}")
    RestaurantFeignResponseDto findRestaurantById(@PathVariable("id") Long id);
}