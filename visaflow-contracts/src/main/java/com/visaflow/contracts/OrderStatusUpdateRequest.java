package com.visaflow.contracts;

import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(@NotNull PaymentStatus status) {
}
