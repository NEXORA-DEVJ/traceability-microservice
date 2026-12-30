package com.pragma.traceability_microservice.domain.usecase;

import com.pragma.traceability_microservice.domain.model.EmployeeEfficiency;
import com.pragma.traceability_microservice.domain.model.OrderEfficiency;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.domain.model.OrderTrace;

import java.time.Duration;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

class EfficiencyCalculator {

    private static final Set<OrderStatus> REQUIRED_STATUSES =
            Set.of(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, OrderStatus.DELIVERED);

    List<OrderEfficiency> calculateDeliveredOrders(List<OrderTrace> orderTraces) {

        Map<Long, List<OrderTrace>> tracesByOrder = orderTraces.stream()
                .collect(Collectors.groupingBy(OrderTrace::getOrderId, LinkedHashMap::new, Collectors.toList()));

        return tracesByOrder.values()
                .stream()
                .map(this::calculateOrder)
                .flatMap(Optional::stream)
                .toList();
    }

    List<EmployeeEfficiency> rankEmployees(List<OrderEfficiency> deliveredOrders) {

        Map<Long, List<OrderEfficiency>> ordersByEmployee = deliveredOrders.stream()
                .collect(Collectors.groupingBy(OrderEfficiency::employeeId));

        return ordersByEmployee.entrySet()
                .stream()
                .map(entry -> calculateEmployee(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(EmployeeEfficiency::averageAttentionTime)
                        .thenComparing(EmployeeEfficiency::employeeId))
                .toList();
    }

    private Optional<OrderEfficiency> calculateOrder(List<OrderTrace> tracesOfOrder) {

        Map<OrderStatus, OrderTrace> traceByStatus = tracesOfOrder.stream()
                .collect(Collectors.toMap(OrderTrace::getNewStatus, Function.identity(), (first, last) -> last));

        if (!traceByStatus.keySet().containsAll(REQUIRED_STATUSES)) {

            return Optional.empty();
        }

        OrderTrace creation = traceByStatus.get(OrderStatus.PENDING);
        OrderTrace assignment = traceByStatus.get(OrderStatus.IN_PREPARATION);
        OrderTrace delivery = traceByStatus.get(OrderStatus.DELIVERED);

        return Optional.of(new OrderEfficiency(
                creation.getOrderId(),
                assignment.getEmployeeId(),
                creation.getChangedAt(),
                delivery.getChangedAt(),
                Duration.between(creation.getChangedAt(), delivery.getChangedAt()),
                Duration.between(assignment.getChangedAt(), delivery.getChangedAt())
        ));
    }

    private EmployeeEfficiency calculateEmployee(Long employeeId, List<OrderEfficiency> ordersOfEmployee) {

        Duration totalAttentionTime = ordersOfEmployee.stream()
                .map(OrderEfficiency::attentionTime)
                .reduce(Duration.ZERO, Duration::plus);

        return new EmployeeEfficiency(
                employeeId, ordersOfEmployee.size(), totalAttentionTime.dividedBy(ordersOfEmployee.size()));
    }
}