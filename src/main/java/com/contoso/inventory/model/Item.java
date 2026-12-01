package com.contoso.inventory.model;

import java.math.BigDecimal;

public record Item(
        long id,
        String sku,
        String name,
        String category,
        int quantity,
        int reorderLevel,
        BigDecimal unitPrice
) {
}
