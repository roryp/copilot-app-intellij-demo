package com.contoso.inventory.web;

import com.contoso.inventory.model.Item;
import com.contoso.inventory.model.RestockSummary;
import com.contoso.inventory.service.InventoryStore;
import com.contoso.inventory.service.PricingCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final InventoryStore store;
    private final PricingCalculator pricingCalculator;

    public ItemController(InventoryStore store, PricingCalculator pricingCalculator) {
        this.store = store;
        this.pricingCalculator = pricingCalculator;
    }

    @GetMapping
    public List<Item> list() {
        return store.findAll();
    }

    @GetMapping("/restock-summary")
    public RestockSummary restockSummary() {
        List<Item> items = store.findAll().stream()
                .filter(pricingCalculator::needsRestock)
                .toList();
        BigDecimal totalRestockCost = items.stream()
                .map(pricingCalculator::restockCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new RestockSummary(items, items.size(), totalRestockCost);
    }

    @GetMapping("/{sku}")
    public Item getBySku(@PathVariable String sku) {
        return store.findBySku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown SKU: " + sku));
    }
}
