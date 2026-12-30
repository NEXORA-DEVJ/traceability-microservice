package com.pragma.traceability_microservice.infrastructure.output.mongo.document;

import com.pragma.traceability_microservice.domain.model.OrderStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@Document(collection = "order_traces")
public class OrderTraceDocument {

    @Id
    private String id;

    @Indexed
    private Long orderId;

    @Indexed
    private Long restaurantId;

    private Long clientId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private LocalDateTime changedAt;
    private Long employeeId;
}