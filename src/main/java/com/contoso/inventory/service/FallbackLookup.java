package com.contoso.inventory.service;

import org.apache.commons.text.lookup.StringLookup;

import java.util.Map;

/** Looks up product fields first, then falls back to Commons Text's built-in lookups. */
class FallbackLookup implements StringLookup {

    private final Map<String, Object> values;
    private final StringLookup fallback;

    FallbackLookup(Map<String, Object> values, StringLookup fallback) {
        this.values = values;
        this.fallback = fallback;
    }

    @Override
    public String lookup(String key) {
        Object value = values.get(key);
        return value != null ? String.valueOf(value) : fallback.lookup(key);
    }
}
