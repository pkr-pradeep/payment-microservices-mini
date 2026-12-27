package com.visaflow.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        String customerReference,
        List<OrderItemRequest> items,
        BigDecimal totalAmount,
        PaymentStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
