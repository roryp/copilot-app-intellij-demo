package com.contoso.inventory.audit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

/** Audit trail for stock changes. Uses Log4j 2 directly, as the 2019 audit team asked. */
@Component
public class AuditLogger {

    private static final Logger AUDIT = LogManager.getLogger("AUDIT");

    public void productCreated(String sku) {
        AUDIT.info("Product created: {}", sku);
    }

    public void stockChanged(String sku, int before, int after) {
        AUDIT.info("Stock changed for {}: {} -> {}", sku, before, after);
    }
}
