package com.visaflow.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateNotificationRequest(
        @NotNull UUID transactionId,
        @NotBlank @Size(max = 200) String destination,
        @NotBlank @Size(max = 1000) String message) {
}
