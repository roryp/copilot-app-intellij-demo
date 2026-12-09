package com.contoso.inventory;

import com.contoso.inventory.model.Item;
import com.contoso.inventory.model.RestockPlan;
import com.contoso.inventory.service.PricingCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PricingCalculatorTest {

    private final PricingCalculator calculator = new PricingCalculator();

    @Test
    void itemClearlyBelowReorderLevelNeedsRestock() {
        Item tent = item("CNT-TENT-01", 3, 8, "149.99");

        assertThat(calculator.needsRestock(tent)).isTrue();
        assertThat(calculator.restockQuantity(tent)).isEqualTo(13);
        assertThat(calculator.discountedUnitPrice(tent)).isEqualByComparingTo("134.99");
        assertThat(calculator.restockCost(tent)).isEqualByComparingTo("1754.87");
    }

    @Test
    void itemAtReorderLevelNeedsRestock() {
        Item mix = item("CNT-MIX-500", 20, 20, "8.99");

        assertThat(calculator.needsRestock(mix)).isTrue();
        assertThat(calculator.restockQuantity(mix)).isEqualTo(20);
        assertThat(calculator.discountRate(mix)).isEqualByComparingTo("0.15");
        assertThat(calculator.discountedUnitPrice(mix)).isEqualByComparingTo("7.64");
        assertThat(calculator.restockCost(mix)).isEqualByComparingTo("152.80");

        RestockPlan plan = calculator.summarize(List.of(mix));

        assertThat(plan.items()).extracting("sku").containsExactly("CNT-MIX-500");
        assertThat(plan.totalRestockCost()).isEqualByComparingTo("152.80");
    }

    @Test
    void itemClearlyAboveReorderLevelDoesNotNeedRestock() {
        Item bag = item("CNT-BAG-04", 12, 6, "89.50");

        assertThat(calculator.needsRestock(bag)).isFalse();
        assertThat(calculator.restockQuantity(bag)).isZero();
        assertThat(calculator.restockCost(bag)).isEqualByComparingTo("0.00");
    }

    @Test
    void foodSkuGetsFifteenPercentDiscount() {
        Item bars = item("CNT-BAR-12", 7, 12, "19.99");

        assertThat(calculator.discountRate(bars)).isEqualByComparingTo("0.15");
        assertThat(calculator.discountedUnitPrice(bars)).isEqualByComparingTo("16.99");
        assertThat(calculator.restockQuantity(bars)).isEqualTo(17);
        assertThat(calculator.restockCost(bars)).isEqualByComparingTo("288.83");
    }

    @Test
    void summarizeIncludesOnlyItemsThatNeedRestock() {
        Item tent = item("CNT-TENT-01", 3, 8, "149.99");
        Item bag = item("CNT-BAG-04", 12, 6, "89.50");
        Item stove = item("CNT-STOVE-2", 2, 5, "59.00");

        RestockPlan plan = calculator.summarize(List.of(tent, bag, stove));

        assertThat(plan.items()).extracting("sku").containsExactly("CNT-TENT-01", "CNT-STOVE-2");
        assertThat(plan.totalRestockCost()).isEqualByComparingTo("2203.27");
    }

    private static Item item(String sku, int quantity, int reorderLevel, String unitPrice) {
        return new Item(1L, sku, sku, "Camping", quantity, reorderLevel, new BigDecimal(unitPrice));
    }
}
