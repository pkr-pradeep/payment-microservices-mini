package com.visaflow.inventory.dto;

import com.visaflow.inventory.entity.ReservationStatus;
import java.time.Instant;
import java.util.UUID;

public record ReservationResponse(
        UUID reservationId, UUID orderId, String productCode, int quantity,
        ReservationStatus status, Instant createdAt) {
}
