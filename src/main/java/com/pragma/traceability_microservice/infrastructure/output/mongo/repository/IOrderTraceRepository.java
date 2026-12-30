package com.pragma.traceability_microservice.infrastructure.output.mongo.repository;

import com.pragma.traceability_microservice.infrastructure.output.mongo.document.OrderTraceDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IOrderTraceRepository extends MongoRepository<OrderTraceDocument, String> {

    List<OrderTraceDocument> findAllByOrderIdOrderByChangedAtAsc(Long orderId);

    List<OrderTraceDocument> findAllByRestaurantIdOrderByChangedAtAsc(Long restaurantId);
}