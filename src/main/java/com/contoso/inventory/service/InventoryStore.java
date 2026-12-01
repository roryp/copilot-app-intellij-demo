package com.contoso.inventory.service;

import com.contoso.inventory.model.Item;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InventoryStore {

    private final Map<String, Item> itemsBySku = new ConcurrentHashMap<>();

    public InventoryStore() {
        add(new Item(1, "CNT-TENT-01", "Trail Tent 2P", "Camping", 3, 8, new BigDecimal("149.99")));
        add(new Item(2, "CNT-BAG-04", "Sleeping Bag 0C", "Camping", 12, 6, new BigDecimal("89.50")));
        add(new Item(3, "CNT-STOVE-2", "Camp Stove", "Camping", 2, 5, new BigDecimal("59.00")));
        add(new Item(4, "CNT-MIX-500", "Trail Mix 500g", "Food", 20, 20, new BigDecimal("8.99")));
        add(new Item(5, "CNT-BOTTLE-1", "Water Bottle 1L", "Hiking", 40, 15, new BigDecimal("14.95")));
        add(new Item(6, "CNT-POLES-2", "Trekking Poles", "Hiking", 4, 10, new BigDecimal("44.00")));
        add(new Item(7, "CNT-BAR-12", "Energy Bar 12-pk", "Food", 7, 12, new BigDecimal("19.99")));
        add(new Item(8, "CNT-LAMP-01", "Headlamp", "Hiking", 15, 15, new BigDecimal("24.50")));
    }

    public List<Item> findAll() {
        return itemsBySku.values().stream()
                .sorted(Comparator.comparing(Item::id))
                .toList();
    }

    public Optional<Item> findBySku(String sku) {
        return Optional.ofNullable(itemsBySku.get(sku));
    }

    private void add(Item item) {
        itemsBySku.put(item.sku(), item);
    }
}
