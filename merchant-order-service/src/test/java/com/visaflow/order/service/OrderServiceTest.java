package com.visaflow.order.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.visaflow.contracts.PaymentStatus;
import com.visaflow.order.entity.OrderEntity;
import com.visaflow.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class OrderServiceTest {
    private final OrderRepository orders = mock(OrderRepository.class);
    private final OrderService service = new OrderService(orders);

    @Test
    void allowsOnlySpecifiedForwardTransitions() {
        for (PaymentStatus[] transition : new PaymentStatus[][] {
                new PaymentStatus[] {PaymentStatus.PENDING, PaymentStatus.PROCESSING},
                new PaymentStatus[] {PaymentStatus.PROCESSING, PaymentStatus.APPROVED},
                new PaymentStatus[] {PaymentStatus.PROCESSING, PaymentStatus.DECLINED},
                new PaymentStatus[] {PaymentStatus.PROCESSING, PaymentStatus.FAILED}}) {
            UUID orderId = UUID.randomUUID();
            OrderEntity current = order(orderId, transition[0]);
            OrderEntity updated = order(orderId, transition[1]);
            when(orders.findById(orderId)).thenReturn(Optional.of(current), Optional.of(updated));
            when(orders.updateStatusIfCurrent(eq(orderId), eq(transition[0]), eq(transition[1]), any()))
                    .thenReturn(1);

            assertEquals(transition[1], service.updateStatus(orderId, transition[1]).status());
        }
    }

    @Test
    void rejectsChangingApprovedOrderToDeclinedOrFailed() {
        for (PaymentStatus target : List.of(PaymentStatus.DECLINED, PaymentStatus.FAILED)) {
            UUID orderId = UUID.randomUUID();
            OrderEntity approvedOrder = order(orderId, PaymentStatus.APPROVED);
            when(orders.findById(orderId)).thenReturn(Optional.of(approvedOrder));

            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class, () -> service.updateStatus(orderId, target));

            assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            verify(orders, never()).updateStatusIfCurrent(eq(orderId), any(), any(), any());
        }
    }

    @Test
    void returnsConflictWhenAnotherUpdateWinsTheCompareAndSet() {
        UUID orderId = UUID.randomUUID();
        OrderEntity processingOrder = order(orderId, PaymentStatus.PROCESSING);
        when(orders.findById(orderId)).thenReturn(Optional.of(processingOrder));
        when(orders.updateStatusIfCurrent(
                eq(orderId), eq(PaymentStatus.PROCESSING), eq(PaymentStatus.FAILED), any()))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateStatus(orderId, PaymentStatus.FAILED));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(orders, times(1)).findById(orderId);
    }

    private static OrderEntity order(UUID id, PaymentStatus status) {
        OrderEntity order = mock(OrderEntity.class);
        when(order.getId()).thenReturn(id);
        when(order.getCustomerReference()).thenReturn("customer-test");
        when(order.getTotalAmount()).thenReturn(new BigDecimal("10.00"));
        when(order.getStatus()).thenReturn(status);
        when(order.getItems()).thenReturn(List.of());
        when(order.getCreatedAt()).thenReturn(Instant.EPOCH);
        when(order.getUpdatedAt()).thenReturn(Instant.EPOCH);
        return order;
    }
}
