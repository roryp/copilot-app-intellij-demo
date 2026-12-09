package com.contoso.inventory.web;

import com.contoso.inventory.model.Item;
import com.contoso.inventory.model.RestockPlan;
import com.contoso.inventory.service.InventoryStore;
import com.contoso.inventory.service.PricingCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final InventoryStore store;
    private final PricingCalculator calculator;

    public ItemController(InventoryStore store, PricingCalculator calculator) {
        this.store = store;
        this.calculator = calculator;
    }

    @GetMapping
    public List<Item> list() {
        return store.findAll();
    }

    @GetMapping("/restock-summary")
    public RestockPlan restockSummary() {
        return calculator.summarize(store.findAll());
    }

    @GetMapping("/{sku}")
    public Item getBySku(@PathVariable String sku) {
        return store.findBySku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown SKU: " + sku));
    }
}
