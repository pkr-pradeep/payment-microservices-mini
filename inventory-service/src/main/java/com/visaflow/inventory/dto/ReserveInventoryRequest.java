package com.visaflow.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ReserveInventoryRequest(
        @NotNull UUID orderId,
        @NotBlank String productCode,
        @Min(1) int quantity) {
}
