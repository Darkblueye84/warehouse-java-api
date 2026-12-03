package com.vcaggiula.warehouse.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public final class Sku {
    private static final Pattern VALID = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$");

    private final String value;

    public Sku(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        String trimmed = value.trim();
        if (!VALID.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid SKU format: " + trimmed);
        }
        this.value = trimmed;
    }

    public String value() {
        return value;
    }

    public static Sku of(String value) {
        return new Sku(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sku sku)) return false;
        return value.equals(sku.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}