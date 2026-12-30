package com.pragma.traceability_microservice.domain.usecase;

import com.pragma.traceability_microservice.domain.api.IOrderTraceServicePort;
import com.pragma.traceability_microservice.domain.exception.InvalidOrderTraceDataException;
import com.pragma.traceability_microservice.domain.exception.NotOrderClientException;
import com.pragma.traceability_microservice.domain.exception.OrderTraceNotFoundException;
import com.pragma.traceability_microservice.domain.model.AuthenticatedUser;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import com.pragma.traceability_microservice.domain.model.RoleName;
import com.pragma.traceability_microservice.domain.spi.IAuthenticatedUserPort;
import com.pragma.traceability_microservice.domain.spi.IOrderTracePersistencePort;
import com.pragma.traceability_microservice.domain.util.DomainConstants;
import com.pragma.traceability_microservice.domain.util.DomainMessages;
import com.pragma.traceability_microservice.domain.util.FieldName;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class OrderTraceUseCase implements IOrderTraceServicePort {

    private final IOrderTracePersistencePort orderTracePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public OrderTraceUseCase(
            IOrderTracePersistencePort orderTracePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.orderTracePersistencePort = orderTracePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public void registerTrace(OrderTrace orderTrace) {

        validateTraceFields(orderTrace);

        AuthenticatedUser user = authenticatedUserPort.getAuthenticatedUser();
        validateClientOwnsOrder(user, orderTrace.getClientId());

        orderTrace.setEmployeeId(user.hasRole(RoleName.EMPLOYEE) ? user.id() : null);
        orderTrace.setChangedAt(LocalDateTime.now(ZoneId.of(DomainConstants.TIME_ZONE_ID)));

        orderTracePersistencePort.saveTrace(orderTrace);
    }

    @Override
    public List<OrderTrace> findTracesOfOrder(Long orderId) {

        validatePositiveId(orderId, FieldName.ORDER_ID);

        List<OrderTrace> orderTraces = orderTracePersistencePort.findByOrderIdInChronologicalOrder(orderId);

        if (orderTraces.isEmpty()) {

            throw new OrderTraceNotFoundException(DomainMessages.tracesNotFound(orderId));
        }

        validateClientOwnsOrder(authenticatedUserPort.getAuthenticatedUser(), orderTraces.getFirst().getClientId());

        return orderTraces;
    }

    private void validateTraceFields(OrderTrace orderTrace) {

        if (orderTrace == null) {

            throw new InvalidOrderTraceDataException(DomainMessages.TRACE_DATA_NULL);
        }

        validatePositiveId(orderTrace.getOrderId(), FieldName.ORDER_ID);
        validatePositiveId(orderTrace.getClientId(), FieldName.CLIENT_ID);
        validatePositiveId(orderTrace.getRestaurantId(), FieldName.RESTAURANT_ID);
        validateStatuses(orderTrace);
    }

    private void validateStatuses(OrderTrace orderTrace) {

        if (orderTrace.getNewStatus() == null) {

            throw new InvalidOrderTraceDataException(DomainMessages.requiredField(FieldName.NEW_STATUS));
        }

        if (orderTrace.getPreviousStatus() == null && orderTrace.getNewStatus() != OrderStatus.PENDING) {

            throw new InvalidOrderTraceDataException(DomainMessages.requiredField(FieldName.PREVIOUS_STATUS));
        }
    }

    private void validatePositiveId(Long id, FieldName field) {

        if (id == null || id <= 0) {

            throw new InvalidOrderTraceDataException(DomainMessages.positiveField(field));
        }
    }

    private void validateClientOwnsOrder(AuthenticatedUser user, Long clientId) {

        if (user.hasRole(RoleName.CLIENT) && !user.id().equals(clientId)) {

            throw new NotOrderClientException(DomainMessages.NOT_ORDER_CLIENT);
        }
    }
}