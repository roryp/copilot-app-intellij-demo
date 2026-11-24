package com.contoso.inventory.service;

import com.contoso.inventory.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ReorderServiceTest {

    @Test
    void fillsInTheProductFields() {
        Product lamp = new Product("LAMP-H", "Head lamp", new BigDecimal("24.95"), 4);
        assertThat(ReorderService.render("Reorder ${sku} (${name}): only ${stock} left.", lamp))
                .isEqualTo("Reorder LAMP-H (Head lamp): only 4 left.");
    }
}
