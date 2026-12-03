package com.vcaggiula.warehouse.domain;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class Stock {
    private final Sku sku;
    private final ConcurrentHashMap<String, Long> quantitiesByLocation;

    public Stock(Sku sku) {
        this.sku = Objects.requireNonNull(sku);
        this.quantitiesByLocation = new ConcurrentHashMap<>();
    }

    public Stock(Sku sku, Map<String, Long> quantitiesByLocation) {
        this.sku = Objects.requireNonNull(sku);
        this.quantitiesByLocation = new ConcurrentHashMap<>();
        if (quantitiesByLocation != null) {
            quantitiesByLocation.forEach((loc, qty) -> {
                requireLocation(loc);
                requireNonNegative(qty);
                this.quantitiesByLocation.put(loc.trim(), qty);
            });
        }
    }

    public Sku sku() {
        return sku;
    }

    public Map<String, Long> quantitiesByLocation() {
        return Collections.unmodifiableMap(quantitiesByLocation);
    }

    public long quantityAt(String location) {
        requireLocation(location);
        return quantitiesByLocation.getOrDefault(location.trim(), 0L);
    }

    public long totalQuantity() {
        return quantitiesByLocation.values().stream().mapToLong(Long::longValue).sum();
    }

    public void setQuantity(String location, long quantity) {
        requireLocation(location);
        requireNonNegative(quantity);
        String loc = location.trim();
        if (quantity == 0) {
            quantitiesByLocation.remove(loc);
        } else {
            quantitiesByLocation.put(loc, quantity);
        }
    }

    public void addQuantity(String location, long delta) {
        requireLocation(location);
        String loc = location.trim();
        quantitiesByLocation.merge(loc, delta, Long::sum);
        long current = quantitiesByLocation.getOrDefault(loc, 0L);
        if (current < 0) {
            quantitiesByLocation.put(loc, current - delta);
            throw new IllegalStateException("Insufficient stock at " + loc);
        }
        if (current == 0) {
            quantitiesByLocation.remove(loc);
        }
    }

    private static void requireLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location must not be blank");
        }
    }

    private static void requireNonNegative(long quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must be non-negative");
        }
    }
}