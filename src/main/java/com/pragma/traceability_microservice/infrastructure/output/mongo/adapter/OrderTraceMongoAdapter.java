package com.pragma.traceability_microservice.infrastructure.output.mongo.adapter;

import com.pragma.traceability_microservice.domain.model.OrderTrace;
import com.pragma.traceability_microservice.domain.spi.IOrderTracePersistencePort;
import com.pragma.traceability_microservice.infrastructure.output.mongo.mapper.IOrderTraceDocumentMapper;
import com.pragma.traceability_microservice.infrastructure.output.mongo.repository.IOrderTraceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderTraceMongoAdapter implements IOrderTracePersistencePort {

    private final IOrderTraceRepository orderTraceRepository;
    private final IOrderTraceDocumentMapper orderTraceDocumentMapper;

    @Override
    public void saveTrace(OrderTrace orderTrace) {

        orderTraceRepository.save(orderTraceDocumentMapper.toDocument(orderTrace));
    }

    @Override
    public List<OrderTrace> findByOrderIdInChronologicalOrder(Long orderId) {

        return orderTraceRepository.findAllByOrderIdOrderByChangedAtAsc(orderId)
                .stream()
                .map(orderTraceDocumentMapper::toOrderTrace)
                .toList();
    }
}