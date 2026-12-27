package com.visaflow.contracts;

import java.math.BigDecimal;
import java.util.UUID;

public record BankAccountResponse(UUID accountId, BigDecimal balance, boolean active) {
}
