package com.contoso.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ItemApiTest {

    @Autowired
    MockMvc mvc;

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
    void restockSummaryListsItemsBelowReorderLevel() throws Exception {
        mvc.perform(get("/api/items/restock-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.sku == 'CNT-TENT-01')].restockQuantity").value(13))
                .andExpect(jsonPath("$.items[?(@.sku == 'CNT-TENT-01')].unitPrice").value(134.99))
                .andExpect(jsonPath("$.items[?(@.sku == 'CNT-TENT-01')].lineCost").value(1754.87))
                .andExpect(jsonPath("$.items[?(@.sku == 'CNT-STOVE-2')].restockQuantity").value(8))
                .andExpect(jsonPath("$.items[?(@.sku == 'CNT-BOTTLE-1')]").isEmpty())
                .andExpect(jsonPath("$.totalRestockCost").isNumber());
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
