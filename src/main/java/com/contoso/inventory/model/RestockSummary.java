package com.contoso.inventory.model;

import java.math.BigDecimal;
import java.util.List;

public record RestockSummary(
        List<Item> items,
        int itemCount,
        BigDecimal totalRestockCost
) {
}
