package com.contoso.inventory.service;

import com.contoso.inventory.model.Item;
import com.contoso.inventory.model.RestockLine;
import com.contoso.inventory.model.RestockPlan;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class PricingCalculator {

    private static final RoundingMode MONEY = RoundingMode.HALF_UP;
    private static final int CENTS = 2;

    /**
     * Supplier price book. Each line is {@code skuRegex,discountRate}
     * where the rate is a fraction (0.10 = 10% off). When several patterns
     * match a SKU, the highest discount wins.
     */
    static final String SUPPLIER_PRICE_BOOK = """
            # Contoso Outdoor — current supplier contract
            ^CNT-TENT-.*,0.10
            ^CNT-BAG-.*,0.08
            ^CNT-STOVE-.*,0.05
            ^CNT-MIX-.*,0.15
            ^CNT-BOTTLE-.*,0.05
            ^CNT-POLES-.*,0.12
            ^CNT-BAR-.*,0.15
            ^CNT-LAMP-.*,0.07
            # Seasonal and regional agreements still on the contract
            ^CNT-CAMP-.*,0.04
            ^CNT-HIKE-.*,0.04
            ^CNT-FOOD-.*,0.10
            ^CNT-WINTER-.*,0.12
            ^CNT-SUMMER-.*,0.06
            ^CNT-KIDS-.*,0.08
            ^CNT-PRO-.*,0.03
            ^CNT-RENTAL-.*,0.02
            ^CNT-CLEAR-.*,0.25
            ^CNT-OUTLET-.*,0.20
            ^EU-CNT-TENT-.*,0.09
            ^EU-CNT-BAG-.*,0.07
            ^EU-CNT-STOVE-.*,0.05
            ^EU-CNT-MIX-.*,0.12
            ^EU-CNT-BOTTLE-.*,0.05
            ^EU-CNT-POLES-.*,0.10
            ^EU-CNT-BAR-.*,0.12
            ^EU-CNT-LAMP-.*,0.06
            ^UK-CNT-TENT-.*,0.08
            ^UK-CNT-BAG-.*,0.07
            ^UK-CNT-STOVE-.*,0.04
            ^UK-CNT-MIX-.*,0.12
            ^UK-CNT-BOTTLE-.*,0.04
            ^UK-CNT-POLES-.*,0.10
            ^UK-CNT-BAR-.*,0.12
            ^UK-CNT-LAMP-.*,0.06
            ^NA-CNT-TENT-.*,0.11
            ^NA-CNT-BAG-.*,0.09
            ^NA-CNT-STOVE-.*,0.06
            ^NA-CNT-MIX-.*,0.16
            ^NA-CNT-BOTTLE-.*,0.06
            ^NA-CNT-POLES-.*,0.13
            ^NA-CNT-BAR-.*,0.16
            ^NA-CNT-LAMP-.*,0.08
            ^APAC-CNT-TENT-.*,0.09
            ^APAC-CNT-BAG-.*,0.08
            ^APAC-CNT-STOVE-.*,0.05
            ^APAC-CNT-MIX-.*,0.14
            ^APAC-CNT-BOTTLE-.*,0.05
            ^APAC-CNT-POLES-.*,0.11
            ^APAC-CNT-BAR-.*,0.14
            ^APAC-CNT-LAMP-.*,0.07
            ^CNT-REFURB-TENT-.*,0.18
            ^CNT-REFURB-BAG-.*,0.16
            ^CNT-REFURB-STOVE-.*,0.14
            ^CNT-REFURB-POLES-.*,0.15
            ^CNT-REFURB-LAMP-.*,0.15
            """;

    private static final List<DiscountRule> DISCOUNT_RULES = parsePriceBook();

    private record DiscountRule(Pattern pattern, BigDecimal rate) {}

    private static List<DiscountRule> parsePriceBook() {
        List<DiscountRule> rules = new ArrayList<>();
        for (String line : SUPPLIER_PRICE_BOOK.lines().toList()) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] parts = trimmed.split(",", -1);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid supplier price book line: " + line);
            }
            rules.add(new DiscountRule(
                    Pattern.compile(parts[0].trim()),
                    new BigDecimal(parts[1].trim())));
        }
        return List.copyOf(rules);
    }

    /**
     * An item needs restocking when on-hand quantity is at or below its reorder level.
     */
    public boolean needsRestock(Item item) {
        return item.quantity() <= item.reorderLevel();
    }

    /**
     * Units to order to bring the item up to twice its reorder level.
     * Returns 0 when the item does not need restocking.
     */
    public int restockQuantity(Item item) {
        if (!needsRestock(item)) {
            return 0;
        }
        return item.reorderLevel() * 2 - item.quantity();
    }

    /**
     * Looks up the supplier discount for a SKU by matching it against the
     * price book. Rates are parsed and patterns compiled once; the highest
     * matching discount wins.
     */
    public BigDecimal discountRate(Item item) {
        BigDecimal best = BigDecimal.ZERO;
        for (DiscountRule rule : DISCOUNT_RULES) {
            if (rule.pattern().matcher(item.sku()).matches()
                    && rule.rate().compareTo(best) > 0) {
                best = rule.rate();
            }
        }
        return best;
    }

    public BigDecimal discountedUnitPrice(Item item) {
        BigDecimal rate = discountRate(item);
        return item.unitPrice()
                .multiply(BigDecimal.ONE.subtract(rate))
                .setScale(CENTS, MONEY);
    }

    public BigDecimal restockCost(Item item) {
        int quantity = restockQuantity(item);
        if (quantity == 0) {
            return BigDecimal.ZERO.setScale(CENTS, MONEY);
        }
        return discountedUnitPrice(item)
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(CENTS, MONEY);
    }

    public RestockPlan summarize(List<Item> items) {
        List<RestockLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO.setScale(CENTS, MONEY);
        for (Item item : items) {
            if (!needsRestock(item)) {
                continue;
            }
            RestockLine line = new RestockLine(
                    item.sku(),
                    item.name(),
                    item.quantity(),
                    item.reorderLevel(),
                    restockQuantity(item),
                    discountedUnitPrice(item),
                    restockCost(item)
            );
            lines.add(line);
            total = total.add(line.lineCost());
        }
        return new RestockPlan(List.copyOf(lines), total);
    }
}
