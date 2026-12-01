package com.contoso.inventory;

import com.contoso.inventory.model.Item;
import com.contoso.inventory.model.RestockPlan;
import com.contoso.inventory.service.PricingCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Throughput test for the IntelliJ Profiler.
 * <p>
 * In IntelliJ: right-click this class → More Run/Debug → Profile 'ProfileDemoTest'.
 * The flame graph should highlight {@code PricingCalculator.discountRate}
 * (it re-parses the supplier price book and compiles a regex for every SKU on every call).
 */
class ProfileDemoTest {

    private static final int CATALOG_SIZE = 120;
    private static final int ITERATIONS = 400;

    private final PricingCalculator calculator = new PricingCalculator();

    @Test
    void summarizeCatalogRepeatedly() {
        List<Item> catalog = catalog();
        RestockPlan last = null;
        for (int i = 0; i < ITERATIONS; i++) {
            last = calculator.summarize(catalog);
        }

        assertThat(last).isNotNull();
        assertThat(last.items()).isNotEmpty();
        assertThat(last.totalRestockCost()).isGreaterThan(BigDecimal.ZERO);
    }

    /**
     * A larger stand-in for the store catalog so the discount lookup has
     * enough work to show up clearly in a profiler session.
     */
    private static List<Item> catalog() {
        String[] prefixes = {
                "CNT-TENT", "CNT-BAG", "CNT-STOVE", "CNT-MIX",
                "CNT-BOTTLE", "CNT-POLES", "CNT-BAR", "CNT-LAMP"
        };
        List<Item> items = new ArrayList<>(CATALOG_SIZE);
        for (int i = 0; i < CATALOG_SIZE; i++) {
            String prefix = prefixes[i % prefixes.length];
            int reorderLevel = 10 + (i % 8);
            int quantity = i % 3 == 0 ? reorderLevel + 8 : Math.max(0, reorderLevel - 3);
            items.add(new Item(
                    i + 1,
                    prefix + "-" + i,
                    prefix + " item " + i,
                    "Outdoor",
                    quantity,
                    reorderLevel,
                    new BigDecimal("19.99")
            ));
        }
        return List.copyOf(items);
    }
}
