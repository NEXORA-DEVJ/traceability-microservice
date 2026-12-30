package com.pragma.traceability_microservice.domain.usecase;

import com.pragma.traceability_microservice.domain.exception.InvalidRestaurantIdException;
import com.pragma.traceability_microservice.domain.exception.NotRestaurantOwnerException;
import com.pragma.traceability_microservice.domain.exception.RestaurantNotFoundException;
import com.pragma.traceability_microservice.domain.model.AuthenticatedUser;
import com.pragma.traceability_microservice.domain.model.EmployeeEfficiency;
import com.pragma.traceability_microservice.domain.model.OrderEfficiency;
import com.pragma.traceability_microservice.domain.model.OrderStatus;
import com.pragma.traceability_microservice.domain.model.OrderTrace;
import com.pragma.traceability_microservice.domain.model.RestaurantEfficiency;
import com.pragma.traceability_microservice.domain.model.RoleName;
import com.pragma.traceability_microservice.domain.spi.IAuthenticatedUserPort;
import com.pragma.traceability_microservice.domain.spi.IOrderTracePersistencePort;
import com.pragma.traceability_microservice.domain.spi.IRestaurantExternalPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEfficiencyUseCaseTest {

    private static final Long RESTAURANT_ID = 5L;
    private static final Long OWNER_ID = 2L;
    private static final Long OTHER_OWNER_ID = 3L;
    private static final Long FAST_EMPLOYEE_ID = 21L;
    private static final Long SLOW_EMPLOYEE_ID = 20L;
    private static final LocalDateTime OPENING = LocalDateTime.of(2026, 12, 28, 12, 0);

    @Mock
    private IOrderTracePersistencePort orderTracePersistencePort;

    @Mock
    private IRestaurantExternalPort restaurantExternalPort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    @InjectMocks
    private RestaurantEfficiencyUseCase restaurantEfficiencyUseCase;

    @Test
    void shouldCalculateTimeFromPendingToDelivered() {

        givenOwner(OWNER_ID);
        givenTraces(deliveredOrder(1L, SLOW_EMPLOYEE_ID, 5, 30));

        RestaurantEfficiency efficiency = restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID);

        assertEquals(RESTAURANT_ID, efficiency.restaurantId());
        assertEquals(List.of(new OrderEfficiency(1L, SLOW_EMPLOYEE_ID, OPENING, OPENING.plusMinutes(30),
                Duration.ofMinutes(30), Duration.ofMinutes(25))), efficiency.orders());
    }

    @Test
    void shouldRankEmployeesFromLowestToHighestAverageAttentionTime() {

        givenOwner(OWNER_ID);
        givenTraces(
                deliveredOrder(1L, SLOW_EMPLOYEE_ID, 0, 20),
                deliveredOrder(2L, SLOW_EMPLOYEE_ID, 0, 40),
                deliveredOrder(3L, FAST_EMPLOYEE_ID, 50, 60));

        RestaurantEfficiency efficiency = restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID);

        assertEquals(List.of(
                new EmployeeEfficiency(FAST_EMPLOYEE_ID, 1, Duration.ofMinutes(10)),
                new EmployeeEfficiency(SLOW_EMPLOYEE_ID, 2, Duration.ofMinutes(30))
        ), efficiency.employeeRanking());
    }

    @Test
    void shouldIgnoreCancelledAndUnfinishedOrders() {

        givenOwner(OWNER_ID);
        givenTraces(
                Stream.of(buildTrace(1L, OrderStatus.PENDING, null, 0), buildTrace(1L, OrderStatus.CANCELLED, null, 2)),
                Stream.of(buildTrace(2L, OrderStatus.PENDING, null, 0),
                        buildTrace(2L, OrderStatus.IN_PREPARATION, SLOW_EMPLOYEE_ID, 3),
                        buildTrace(2L, OrderStatus.READY, SLOW_EMPLOYEE_ID, 9)),
                deliveredOrder(3L, FAST_EMPLOYEE_ID, 1, 10));

        RestaurantEfficiency efficiency = restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID);

        assertEquals(List.of(3L), efficiency.orders().stream().map(OrderEfficiency::orderId).toList());
        assertEquals(List.of(FAST_EMPLOYEE_ID),
                efficiency.employeeRanking().stream().map(EmployeeEfficiency::employeeId).toList());
    }

    @Test
    void shouldIgnoreDeliveredOrdersWithIncompleteHistory() {

        givenOwner(OWNER_ID);
        givenTraces(Stream.of(buildTrace(1L, OrderStatus.DELIVERED, SLOW_EMPLOYEE_ID, 10)));

        assertTrue(restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID).orders().isEmpty());
    }

    @Test
    void shouldCreditTheOrderToTheEmployeeWhoTookIt() {

        givenOwner(OWNER_ID);
        givenTraces(Stream.of(
                buildTrace(1L, OrderStatus.PENDING, null, 0),
                buildTrace(1L, OrderStatus.IN_PREPARATION, SLOW_EMPLOYEE_ID, 1),
                buildTrace(1L, OrderStatus.READY, SLOW_EMPLOYEE_ID, 8),
                buildTrace(1L, OrderStatus.DELIVERED, FAST_EMPLOYEE_ID, 9)));

        RestaurantEfficiency efficiency = restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID);

        assertEquals(SLOW_EMPLOYEE_ID, efficiency.employeeRanking().getFirst().employeeId());
    }

    @Test
    void shouldReturnEmptyListsWhenRestaurantHasNoDeliveredOrders() {

        givenOwner(OWNER_ID);
        givenTraces();

        RestaurantEfficiency efficiency = restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID);

        assertTrue(efficiency.orders().isEmpty());
        assertTrue(efficiency.employeeRanking().isEmpty());
    }

    @Test
    void shouldRejectOwnerOfAnotherRestaurant() {

        givenOwner(OTHER_OWNER_ID);

        NotRestaurantOwnerException exception = assertThrows(
                NotRestaurantOwnerException.class,
                () -> restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID)
        );

        assertEquals("Only the owner of the restaurant can see its efficiency", exception.getMessage());
        verifyNoInteractions(orderTracePersistencePort);
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {

        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(RESTAURANT_ID)
        );

        assertEquals("Restaurant with id 5 was not found", exception.getMessage());
        verifyNoInteractions(orderTracePersistencePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectInvalidRestaurantId(Long invalidId) {

        InvalidRestaurantIdException exception = assertThrows(
                InvalidRestaurantIdException.class,
                () -> restaurantEfficiencyUseCase.findEfficiencyOfRestaurant(invalidId)
        );

        assertEquals("Restaurant id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantExternalPort, orderTracePersistencePort);
    }

    private void givenOwner(Long authenticatedOwnerId) {

        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(authenticatedUserPort.getAuthenticatedUser())
                .thenReturn(new AuthenticatedUser(authenticatedOwnerId, RoleName.OWNER));
    }

    @SafeVarargs
    private void givenTraces(Stream<OrderTrace>... tracesOfOrders) {

        when(orderTracePersistencePort.findByRestaurantIdInChronologicalOrder(RESTAURANT_ID))
                .thenReturn(Stream.of(tracesOfOrders).flatMap(traces -> traces).toList());
    }

    private Stream<OrderTrace> deliveredOrder(Long orderId, Long employeeId, int assignedMinute, int deliveredMinute) {

        return Stream.of(
                buildTrace(orderId, OrderStatus.PENDING, null, 0),
                buildTrace(orderId, OrderStatus.IN_PREPARATION, employeeId, assignedMinute),
                buildTrace(orderId, OrderStatus.READY, employeeId, deliveredMinute),
                buildTrace(orderId, OrderStatus.DELIVERED, employeeId, deliveredMinute));
    }

    private OrderTrace buildTrace(Long orderId, OrderStatus newStatus, Long employeeId, int minute) {

        OrderTrace orderTrace = new OrderTrace();
        orderTrace.setOrderId(orderId);
        orderTrace.setRestaurantId(RESTAURANT_ID);
        orderTrace.setNewStatus(newStatus);
        orderTrace.setEmployeeId(employeeId);
        orderTrace.setChangedAt(OPENING.plusMinutes(minute));
        return orderTrace;
    }
}