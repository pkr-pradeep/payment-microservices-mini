package com.visaflow.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID paymentId,
        UUID orderId,
        UUID transactionId,
        BigDecimal amount,
        PaymentStatus status,
        String errorCode,
        Instant createdAt,
        Instant updatedAt) {
}
