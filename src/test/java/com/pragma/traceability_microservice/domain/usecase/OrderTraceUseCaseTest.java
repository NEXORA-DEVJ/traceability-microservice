package com.pragma.traceability_microservice.domain.usecase;

import com.pragma.traceability_microservice.domain.exception.InvalidOrderTraceDataException;
import com.pragma.traceability_microservice.domain.exception.NotOrderClientException;
import com.pragma.traceability_microservice.domain.exception.OrderTraceNotFoundException;
import com.pragma.traceability_microservice.domain.model.AuthenticatedUser;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import com.pragma.traceability_microservice.domain.model.RoleName;
import com.pragma.traceability_microservice.domain.spi.IAuthenticatedUserPort;
import com.pragma.traceability_microservice.domain.spi.IOrderTracePersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderTraceUseCaseTest {

    private static final Long ORDER_ID = 30L;
    private static final Long CLIENT_ID = 9L;
    private static final Long OTHER_CLIENT_ID = 10L;
    private static final Long RESTAURANT_ID = 5L;
    private static final Long EMPLOYEE_ID = 20L;

    @Mock
    private IOrderTracePersistencePort orderTracePersistencePort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    @InjectMocks
    private OrderTraceUseCase orderTraceUseCase;

    @Test
    void shouldRegisterChangeWithDateAndEmployeeFromTheToken() {

        OrderTrace orderTrace = buildTrace(OrderStatus.PENDING, OrderStatus.IN_PREPARATION);
        orderTrace.setEmployeeId(999L);
        givenUser(EMPLOYEE_ID, RoleName.EMPLOYEE);

        orderTraceUseCase.registerTrace(orderTrace);

        assertEquals(EMPLOYEE_ID, orderTrace.getEmployeeId());
        assertNotNull(orderTrace.getChangedAt());
        verify(orderTracePersistencePort).saveTrace(orderTrace);
    }

    @Test
    void shouldRegisterCreationByTheClientWithoutEmployeeNorPreviousStatus() {

        OrderTrace orderTrace = buildTrace(null, OrderStatus.PENDING);
        givenUser(CLIENT_ID, RoleName.CLIENT);

        orderTraceUseCase.registerTrace(orderTrace);

        assertNull(orderTrace.getEmployeeId());
        verify(orderTracePersistencePort).saveTrace(orderTrace);
    }

    @Test
    void shouldRejectClientRegisteringChangesOfAnotherClient() {

        OrderTrace orderTrace = buildTrace(OrderStatus.PENDING, OrderStatus.CANCELLED);
        givenUser(OTHER_CLIENT_ID, RoleName.CLIENT);

        assertThrows(NotOrderClientException.class, () -> orderTraceUseCase.registerTrace(orderTrace));

        verifyNoInteractions(orderTracePersistencePort);
    }

    @Test
    void shouldRejectNullTrace() {

        assertInvalidTrace(null, "Order trace data must not be null");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectInvalidIds(Long invalidId) {

        OrderTrace withoutOrder = buildTrace(null, OrderStatus.PENDING);
        withoutOrder.setOrderId(invalidId);
        assertInvalidTrace(withoutOrder, "Order id must be a positive number");

        OrderTrace withoutClient = buildTrace(null, OrderStatus.PENDING);
        withoutClient.setClientId(invalidId);
        assertInvalidTrace(withoutClient, "Client id must be a positive number");

        OrderTrace withoutRestaurant = buildTrace(null, OrderStatus.PENDING);
        withoutRestaurant.setRestaurantId(invalidId);
        assertInvalidTrace(withoutRestaurant, "Restaurant id must be a positive number");
    }

    @Test
    void shouldRejectTraceWithoutNewStatus() {

        assertInvalidTrace(buildTrace(OrderStatus.PENDING, null), "New status is required");
    }

    @Test
    void shouldRequirePreviousStatusWhenOrderIsNotNew() {

        assertInvalidTrace(buildTrace(null, OrderStatus.READY), "Previous status is required");
    }

    @Test
    void shouldReturnTracesOfOwnOrderInTheOrderGivenByPersistence() {

        List<OrderTrace> storedTraces = List.of(
                buildTrace(null, OrderStatus.PENDING),
                buildTrace(OrderStatus.PENDING, OrderStatus.IN_PREPARATION));
        when(orderTracePersistencePort.findByOrderIdInChronologicalOrder(ORDER_ID)).thenReturn(storedTraces);
        givenUser(CLIENT_ID, RoleName.CLIENT);

        assertSame(storedTraces, orderTraceUseCase.findTracesOfOrder(ORDER_ID));
    }

    @Test
    void shouldRejectClientReadingTracesOfAnotherClient() {

        when(orderTracePersistencePort.findByOrderIdInChronologicalOrder(ORDER_ID))
                .thenReturn(List.of(buildTrace(null, OrderStatus.PENDING)));
        givenUser(OTHER_CLIENT_ID, RoleName.CLIENT);

        NotOrderClientException exception = assertThrows(
                NotOrderClientException.class,
                () -> orderTraceUseCase.findTracesOfOrder(ORDER_ID)
        );

        assertEquals("Order belongs to another client", exception.getMessage());
    }

    @Test
    void shouldThrowNotFoundWhenOrderHasNoTraces() {

        when(orderTracePersistencePort.findByOrderIdInChronologicalOrder(ORDER_ID)).thenReturn(List.of());

        OrderTraceNotFoundException exception = assertThrows(
                OrderTraceNotFoundException.class,
                () -> orderTraceUseCase.findTracesOfOrder(ORDER_ID)
        );

        assertEquals("There are no status changes for the order with id 30", exception.getMessage());
    }

    @Test
    void shouldRejectReadingWithInvalidOrderId() {

        assertThrows(InvalidOrderTraceDataException.class, () -> orderTraceUseCase.findTracesOfOrder(0L));

        verifyNoInteractions(orderTracePersistencePort);
    }

    private void assertInvalidTrace(OrderTrace orderTrace, String expectedMessage) {

        InvalidOrderTraceDataException exception = assertThrows(
                InvalidOrderTraceDataException.class,
                () -> orderTraceUseCase.registerTrace(orderTrace)
        );

        assertEquals(expectedMessage, exception.getMessage());
        verifyNoInteractions(orderTracePersistencePort);
    }

    private void givenUser(Long userId, RoleName role) {

        when(authenticatedUserPort.getAuthenticatedUser()).thenReturn(new AuthenticatedUser(userId, role));
    }

    private OrderTrace buildTrace(OrderStatus previousStatus, OrderStatus newStatus) {

        OrderTrace orderTrace = new OrderTrace();
        orderTrace.setOrderId(ORDER_ID);
        orderTrace.setClientId(CLIENT_ID);
        orderTrace.setRestaurantId(RESTAURANT_ID);
        orderTrace.setPreviousStatus(previousStatus);
        orderTrace.setNewStatus(newStatus);
        return orderTrace;
    }
}