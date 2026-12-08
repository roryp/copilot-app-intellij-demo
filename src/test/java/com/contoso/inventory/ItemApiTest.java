package com.contoso.inventory;

import com.contoso.inventory.model.Item;
import com.contoso.inventory.service.InventoryStore;
import com.contoso.inventory.service.PricingCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ItemApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    InventoryStore store;

    @Autowired
    PricingCalculator pricingCalculator;

    @Test
    void summarizesItemsNeedingRestock() throws Exception {
        List<Item> expectedItems = store.findAll().stream()
                .filter(pricingCalculator::needsRestock)
                .toList();
        BigDecimal expectedTotal = expectedItems.stream()
                .map(pricingCalculator::restockCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ResultActions response = mvc.perform(get("/api/items/restock-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(expectedItems.size()))
                .andExpect(jsonPath("$.itemCount").value(expectedItems.size()))
                .andExpect(jsonPath("$.totalRestockCost").value(greaterThan(0.0)))
                .andExpect(jsonPath("$.totalRestockCost").value(expectedTotal.doubleValue()));
        for (int i = 0; i < expectedItems.size(); i++) {
            response.andExpect(jsonPath("$.items[" + i + "].sku").value(expectedItems.get(i).sku()));
        }
    }

    @Test
    void listsAllSeedItems() throws Exception {
        mvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].sku").value("CNT-TENT-01"))
                .andExpect(jsonPath("$[3].sku").value("CNT-MIX-500"))
                .andExpect(jsonPath("$[3].quantity").value(20))
                .andExpect(jsonPath("$[3].reorderLevel").value(20))
                .andExpect(jsonPath("$[7].sku").value("CNT-LAMP-01"))
                .andExpect(jsonPath("$[7].quantity").value(15))
                .andExpect(jsonPath("$[7].reorderLevel").value(15));
    }

    @Test
    void getsItemBySku() throws Exception {
        mvc.perform(get("/api/items/CNT-TENT-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Trail Tent 2P"))
                .andExpect(jsonPath("$.category").value("Camping"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.reorderLevel").value(8));
    }

    @Test
    void unknownSkuReturns404() throws Exception {
        mvc.perform(get("/api/items/NO-SUCH-SKU"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reportsRuntimeVersions() throws Exception {
        mvc.perform(get("/api/version"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.java").isNotEmpty())
                .andExpect(jsonPath("$.springBoot").isNotEmpty());
    }
}
