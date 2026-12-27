package com.visaflow.contracts;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateBankAccountRequest(
        @NotBlank String paymentToken,
        @NotNull @DecimalMin("0.00") @Digits(integer = 15, fraction = 4) BigDecimal openingBalance) {
}
