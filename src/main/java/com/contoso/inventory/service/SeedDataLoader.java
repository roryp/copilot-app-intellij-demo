package com.contoso.inventory.service;

import com.contoso.inventory.model.Product;
import com.contoso.inventory.model.Setting;
import com.contoso.inventory.repo.ProductRepository;
import com.contoso.inventory.repo.SettingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.IOException;
import java.io.InputStream;

/** Loads the starter catalog and settings from seed.yml when the database is empty. */
@Component
public class SeedDataLoader implements CommandLineRunner {

    private final ProductRepository products;
    private final SettingRepository settings;

    public SeedDataLoader(ProductRepository products, SettingRepository settings) {
        this.products = products;
        this.settings = settings;
    }

    public static SeedData read(InputStream in) {
        Yaml yaml = new Yaml(new Constructor(SeedData.class, new LoaderOptions()));
        return yaml.load(in);
    }

    @Override
    public void run(String... args) throws IOException {
        if (products.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource("seed.yml").getInputStream()) {
            SeedData seed = read(in);
            for (SeedData.Item item : seed.products) {
                products.save(new Product(item.sku, item.name, item.price, item.stock));
            }
            settings.save(new Setting("low-stock-threshold", String.valueOf(seed.lowStockThreshold)));
            settings.save(new Setting("reorder-template", seed.reorderTemplate));
        }
    }
}
