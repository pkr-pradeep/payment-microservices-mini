package com.visaflow.contracts;

import java.time.Instant;
import java.util.UUID;

public record AuthorizationResponse(
        UUID transactionId,
        PaymentStatus status,
        String errorCode,
        String message,
        Instant processedAt) {
}
