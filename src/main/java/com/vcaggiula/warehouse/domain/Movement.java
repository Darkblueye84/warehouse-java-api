package com.vcaggiula.warehouse.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Movement {
    private final String id;
    private final Sku sku;
    private final String fromLocation;
    private final String toLocation;
    private final long quantity;
    private final Instant occurredAt;

    public Movement(Sku sku, String fromLocation, String toLocation, long quantity) {
        this(UUID.randomUUID().toString(), sku, fromLocation, toLocation, quantity, Instant.now());
    }

    public Movement(String id, Sku sku, String fromLocation, String toLocation, long quantity, Instant occurredAt) {
        this.id = Objects.requireNonNull(id);
        this.sku = Objects.requireNonNull(sku);
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.quantity = quantity;
        this.occurredAt = Objects.requireNonNull(occurredAt);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Movement quantity must be positive");
        }
        if (fromLocation == null || fromLocation.isBlank()) {
            throw new IllegalArgumentException("fromLocation required");
        }
        if (toLocation == null || toLocation.isBlank()) {
            throw new IllegalArgumentException("toLocation required");
        }
        if (fromLocation.trim().equals(toLocation.trim())) {
            throw new IllegalArgumentException("from and to locations must differ");
        }
    }

    public String id() { return id; }
    public Sku sku() { return sku; }
    public String fromLocation() { return fromLocation; }
    public String toLocation() { return toLocation; }
    public long quantity() { return quantity; }
    public Instant occurredAt() { return occurredAt; }
}