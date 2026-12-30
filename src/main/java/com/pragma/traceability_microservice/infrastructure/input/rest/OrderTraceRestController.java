package com.pragma.traceability_microservice.infrastructure.input.rest;

import com.pragma.traceability_microservice.application.dto.request.RegisterOrderTraceRequestDto;
import com.pragma.traceability_microservice.application.dto.response.OrderTraceResponseDto;
import com.pragma.traceability_microservice.application.handler.IOrderTraceHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.TRACES)
@RequiredArgsConstructor
@Tag(name = "Order traces", description = "Status changes of the orders")
public class OrderTraceRestController {

    private final IOrderTraceHandler orderTraceHandler;

    @Operation(summary = "Register a status change of an order (called by the food court microservice)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Status change registered"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "403", description = "Order belongs to another client")
    })
    @PostMapping
    public ResponseEntity<Void> registerTrace(
            @Valid @RequestBody RegisterOrderTraceRequestDto registerOrderTraceRequestDto
    ) {

        orderTraceHandler.registerTrace(registerOrderTraceRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "List the status changes of an own order in chronological order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status changes of the order"),
            @ApiResponse(responseCode = "400", description = "Invalid order id"),
            @ApiResponse(responseCode = "403", description = "Order belongs to another client"),
            @ApiResponse(responseCode = "404", description = "Order without status changes")
    })
    @GetMapping(ApiPaths.ORDER_SEGMENT)
    public ResponseEntity<List<OrderTraceResponseDto>> findTracesOfOrder(@PathVariable Long orderId) {

        return ResponseEntity.ok(orderTraceHandler.findTracesOfOrder(orderId));
    }
}