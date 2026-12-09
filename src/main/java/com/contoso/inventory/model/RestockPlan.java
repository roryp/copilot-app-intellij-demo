package com.contoso.inventory.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record RestockPlan(
        List<RestockLine> items,
        BigDecimal totalRestockCost
) {
    @JsonProperty
    public int itemCount() {
        return items.size();
    }
}
