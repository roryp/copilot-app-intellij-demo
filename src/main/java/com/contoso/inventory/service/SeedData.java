package com.contoso.inventory.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Shape of src/main/resources/seed.yml. Public fields so SnakeYAML can fill them. */
public class SeedData {

    public List<Item> products = new ArrayList<>();
    public int lowStockThreshold;
    public String reorderTemplate;

    public static class Item {
        public String sku;
        public String name;
        public BigDecimal price;
        public int stock;
    }
}
