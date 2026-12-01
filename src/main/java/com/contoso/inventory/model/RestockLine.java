package com.contoso.inventory.model;

import java.math.BigDecimal;

public record RestockLine(
        String sku,
        String name,
        int quantity,
        int reorderLevel,
        int restockQuantity,
        BigDecimal unitPrice,
        BigDecimal lineCost
) {
}
