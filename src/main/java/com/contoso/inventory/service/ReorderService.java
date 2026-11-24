package com.contoso.inventory.service;

import com.contoso.inventory.model.Product;
import com.contoso.inventory.model.Setting;
import com.contoso.inventory.repo.ProductRepository;
import com.contoso.inventory.repo.SettingRepository;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Builds the reorder messages that go to suppliers, from an admin-editable template. */
@Service
public class ReorderService {

    private final ProductRepository products;
    private final SettingRepository settings;

    public ReorderService(ProductRepository products, SettingRepository settings) {
        this.products = products;
        this.settings = settings;
    }

    public List<String> reorderMessages() {
        int threshold = Integer.parseInt(setting("low-stock-threshold", "5"));
        String template = setting("reorder-template", "Reorder ${sku}");
        return products.findLowStock(threshold).stream()
                .map(p -> render(template, p))
                .collect(Collectors.toList());
    }

    static String render(String template, Product p) {
        Map<String, Object> values = new HashMap<>();
        values.put("sku", p.getSku());
        values.put("name", p.getName());
        values.put("stock", p.getStock());
        // createInterpolator() also expands ${date:...}, ${env:...} and friends in the template.
        StringSubstitutor sub = StringSubstitutor.createInterpolator();
        sub.setVariableResolver(new FallbackLookup(values, sub.getStringLookup()));
        return sub.replace(template);
    }

    private String setting(String key, String fallback) {
        return settings.findById(key).map(Setting::getValue).orElse(fallback);
    }
}
