package com.vcaggiula.warehouse.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Reservation {
    private final String id;
    private final Sku sku;
    private final String location;
    private final long quantity;
    private final Instant createdAt;

    public Reservation(Sku sku, String location, long quantity) {
        this(UUID.randomUUID().toString(), sku, location, quantity, Instant.now());
    }

    public Reservation(String id, Sku sku, String location, long quantity, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.sku = Objects.requireNonNull(sku);
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("location required");
        }
        this.location = location.trim();
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reservation quantity must be positive");
        }
        this.quantity = quantity;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public String id() { return id; }
    public Sku sku() { return sku; }
    public String location() { return location; }
    public long quantity() { return quantity; }
    public Instant createdAt() { return createdAt; }
}