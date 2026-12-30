package com.pragma.traceability_microservice.infrastructure.input.rest;

import com.pragma.traceability_microservice.application.dto.response.RestaurantEfficiencyResponseDto;
import com.pragma.traceability_microservice.application.handler.IRestaurantEfficiencyHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.TRACES)
@RequiredArgsConstructor
@Tag(name = "Restaurant efficiency", description = "Times of the delivered orders and employee ranking")
public class RestaurantEfficiencyRestController {

    private final IRestaurantEfficiencyHandler restaurantEfficiencyHandler;

    @Operation(summary = "Show the time of each delivered order and the employee ranking of an own restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Efficiency, empty lists when nothing was delivered"),
            @ApiResponse(responseCode = "400", description = "Invalid restaurant id"),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not the owner of the restaurant"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found"),
            @ApiResponse(responseCode = "503", description = "Food court service is not available")
    })
    @GetMapping(ApiPaths.EFFICIENCY_SEGMENT)
    public ResponseEntity<RestaurantEfficiencyResponseDto> findEfficiencyOfRestaurant(@PathVariable Long restaurantId) {

        return ResponseEntity.ok(restaurantEfficiencyHandler.findEfficiencyOfRestaurant(restaurantId));
    }
}