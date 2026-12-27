package com.visaflow.inventory.dto;

import java.util.UUID;

public record ProductResponse(UUID id, String productCode, String name, int availableQuantity) {
}
