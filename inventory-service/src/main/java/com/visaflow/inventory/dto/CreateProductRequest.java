package com.visaflow.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateProductRequest(
        @NotBlank String productCode,
        @NotBlank String name,
        @Min(0) int availableQuantity) {
}
