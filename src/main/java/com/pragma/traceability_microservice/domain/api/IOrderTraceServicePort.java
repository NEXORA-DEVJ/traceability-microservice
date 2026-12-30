package com.pragma.traceability_microservice.domain.api;

import com.pragma.traceability_microservice.domain.model.OrderTrace;

import java.util.List;

public interface IOrderTraceServicePort {

    void registerTrace(OrderTrace orderTrace);

    List<OrderTrace> findTracesOfOrder(Long orderId);
}