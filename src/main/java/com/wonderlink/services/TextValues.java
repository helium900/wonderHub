package com.wonderlink.services;

import com.wonderlink.exceptions.BusinessException;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class TextValues {
    private static final int MAX_ITEMS = 20;

    private TextValues() {}

    // LinkedHashSet keeps the entered order and removes duplicates.
    public static Set<String> parse(String value, int maxLength) {
        Set<String> values = new LinkedHashSet<>();
        if (value == null || value.isBlank()) {
            return values;
        }
        for (String part : value.split(",")) {
            String cleaned = part.strip().toLowerCase(Locale.ROOT);
            if (cleaned.length() > maxLength) {
                throw new BusinessException("Each item must be at most " + maxLength + " characters.");
            }
            if (!cleaned.isEmpty()) {
                values.add(cleaned);
            }
        }
        if (values.size() > MAX_ITEMS) {
            throw new BusinessException("Please enter at most " + MAX_ITEMS + " items.");
        }
        return values;
    }
}
