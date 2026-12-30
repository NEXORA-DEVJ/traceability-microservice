package com.pragma.traceability_microservice.application.dto.request;

import com.pragma.traceability_microservice.application.util.RequestValidationMessages;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterOrderTraceRequestDto {

    @Schema(description = "Id of the order that changed", example = "12")
    @NotNull(message = RequestValidationMessages.ORDER_ID_REQUIRED)
    private Long orderId;

    @Schema(description = "Id of the client who placed the order", example = "9")
    @NotNull(message = RequestValidationMessages.CLIENT_ID_REQUIRED)
    private Long clientId;

    @Schema(description = "Id of the restaurant of the order", example = "5")
    @NotNull(message = RequestValidationMessages.RESTAURANT_ID_REQUIRED)
    private Long restaurantId;

    @Schema(description = "Status before the change, empty only when the order is created", example = "PENDING")
    private OrderStatus previousStatus;

    @Schema(description = "Status after the change", example = "IN_PREPARATION")
    @NotNull(message = RequestValidationMessages.NEW_STATUS_REQUIRED)
    private OrderStatus newStatus;
}