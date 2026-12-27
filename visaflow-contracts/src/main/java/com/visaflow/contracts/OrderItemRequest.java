package com.visaflow.contracts;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank String productCode,
        @Min(1) int quantity,
        @NotNull @DecimalMin("0.01") @Digits(integer = 15, fraction = 4) BigDecimal unitPrice) {
}
