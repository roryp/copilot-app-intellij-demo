package com.contoso.inventory.model;

import java.math.BigDecimal;
import java.util.List;

public record RestockPlan(
        List<RestockLine> items,
        BigDecimal totalRestockCost
) {
}
