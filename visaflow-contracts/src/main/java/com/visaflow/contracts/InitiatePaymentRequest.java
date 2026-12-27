package com.visaflow.contracts;

import jakarta.validation.constraints.NotBlank;

public record InitiatePaymentRequest(@NotBlank String paymentToken) {
}
