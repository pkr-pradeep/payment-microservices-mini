package com.visaflow.notification.dto;

import com.visaflow.notification.entity.NotificationStatus;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID notificationId,
        UUID transactionId,
        String destination,
        String message,
        NotificationStatus status,
        Instant createdAt) {
}
