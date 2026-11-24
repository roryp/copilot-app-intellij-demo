package com.contoso.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.main.banner-mode=off")
@AutoConfigureMockMvc
class ProductApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listsTheSixSeededProducts() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(header().exists("X-Response-Time"))
                .andExpect(header().exists("X-Request-Id"));
    }

    @Test
    void oldStoreTillsThatAddATrailingSlashStillWork() throws Exception {
        // The 2019 till software calls /api/products/ with a trailing slash. We can't update the tills.
        mvc.perform(get("/api/products/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void findsAProductBySkuInAnyCase() throws Exception {
        mvc.perform(get("/api/products/tent-2p"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Two-person tent"));
    }

    @Test
    void lowStockProductsGetAReorderMessage() throws Exception {
        mvc.perform(get("/api/reorders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0]", startsWith("Reorder BOOT-M42 (Trail boots (42)): only 0 left.")));
    }

    @Test
    void adminEndpointsNeedTheAdminRole() throws Exception {
        String body = "{\"sku\":\"MAP-1\",\"name\":\"Trail map\",\"price\":9.99,\"stock\":40}";
        mvc.perform(post("/api/admin/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/products").with(httpBasic("clerk", "clerk"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/products").with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("MAP-1"));
    }

    @Test
    void rejectsAProductWithoutAName() throws Exception {
        mvc.perform(post("/api/admin/products").with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"BAD-1\",\"price\":1.00,\"stock\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminCanChangeStock() throws Exception {
        mvc.perform(put("/api/admin/products/STOVE-1/stock").param("stock", "30").with(httpBasic("admin", "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(30));
    }
}
