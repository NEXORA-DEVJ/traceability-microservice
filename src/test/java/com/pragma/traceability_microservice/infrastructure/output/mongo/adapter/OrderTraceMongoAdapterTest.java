package com.pragma.traceability_microservice.infrastructure.output.mongo.adapter;

import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import com.pragma.traceability_microservice.infrastructure.output.mongo.document.OrderTraceDocument;
import com.pragma.traceability_microservice.infrastructure.output.mongo.mapper.IOrderTraceDocumentMapper;
import com.pragma.traceability_microservice.infrastructure.output.mongo.repository.IOrderTraceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderTraceMongoAdapterTest {

    private static final Long ORDER_ID = 30L;
    private static final Long RESTAURANT_ID = 5L;
    private static final LocalDateTime CHANGED_AT = LocalDateTime.of(2026, 12, 28, 12, 30);

    @Mock
    private IOrderTraceRepository orderTraceRepository;

    private OrderTraceMongoAdapter orderTraceMongoAdapter;

    @BeforeEach
    void setUp() {

        orderTraceMongoAdapter = new OrderTraceMongoAdapter(
                orderTraceRepository, Mappers.getMapper(IOrderTraceDocumentMapper.class));
    }

    @Test
    void shouldSaveEveryFieldOfTheTrace() {

        OrderTrace orderTrace = new OrderTrace();
        orderTrace.setOrderId(ORDER_ID);
        orderTrace.setClientId(9L);
        orderTrace.setRestaurantId(5L);
        orderTrace.setPreviousStatus(OrderStatus.PENDING);
        orderTrace.setNewStatus(OrderStatus.IN_PREPARATION);
        orderTrace.setChangedAt(CHANGED_AT);
        orderTrace.setEmployeeId(20L);

        orderTraceMongoAdapter.saveTrace(orderTrace);

        ArgumentCaptor<OrderTraceDocument> documentCaptor = ArgumentCaptor.forClass(OrderTraceDocument.class);
        verify(orderTraceRepository).save(documentCaptor.capture());
        OrderTraceDocument savedDocument = documentCaptor.getValue();
        assertEquals(ORDER_ID, savedDocument.getOrderId());
        assertEquals(9L, savedDocument.getClientId());
        assertEquals(5L, savedDocument.getRestaurantId());
        assertEquals(OrderStatus.PENDING, savedDocument.getPreviousStatus());
        assertEquals(OrderStatus.IN_PREPARATION, savedDocument.getNewStatus());
        assertEquals(CHANGED_AT, savedDocument.getChangedAt());
        assertEquals(20L, savedDocument.getEmployeeId());
    }

    @Test
    void shouldReturnTracesInTheOrderOfTheRepository() {

        when(orderTraceRepository.findAllByOrderIdOrderByChangedAtAsc(ORDER_ID)).thenReturn(List.of(
                buildDocument("a", OrderStatus.PENDING), buildDocument("b", OrderStatus.IN_PREPARATION)));

        List<OrderTrace> orderTraces = orderTraceMongoAdapter.findByOrderIdInChronologicalOrder(ORDER_ID);

        assertEquals(List.of("a", "b"), orderTraces.stream().map(OrderTrace::getId).toList());
        assertEquals(OrderStatus.IN_PREPARATION, orderTraces.getLast().getNewStatus());
    }

    @Test
    void shouldReturnTracesOfTheRestaurantInTheOrderOfTheRepository() {

        when(orderTraceRepository.findAllByRestaurantIdOrderByChangedAtAsc(RESTAURANT_ID)).thenReturn(List.of(
                buildDocument("a", OrderStatus.PENDING), buildDocument("b", OrderStatus.CANCELLED)));

        List<OrderTrace> orderTraces = orderTraceMongoAdapter.findByRestaurantIdInChronologicalOrder(RESTAURANT_ID);

        assertEquals(List.of("a", "b"), orderTraces.stream().map(OrderTrace::getId).toList());
    }

    private OrderTraceDocument buildDocument(String id, OrderStatus newStatus) {

        OrderTraceDocument document = new OrderTraceDocument();
        document.setId(id);
        document.setOrderId(ORDER_ID);
        document.setNewStatus(newStatus);
        document.setChangedAt(CHANGED_AT);
        return document;
    }
}