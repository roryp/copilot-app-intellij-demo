package com.contoso.inventory;

import com.contoso.inventory.service.SeedData;
import com.contoso.inventory.service.SeedDataLoader;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

class SeedDataLoaderTest {

    @Test
    void readsTheSeedCatalog() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/seed.yml")) {
            SeedData seed = SeedDataLoader.read(in);
            assertThat(seed.products).hasSize(6);
            assertThat(seed.lowStockThreshold).isEqualTo(5);
            assertThat(seed.products.get(0).sku).isEqualTo("TENT-2P");
        }
    }
}
