package com.vcaggiula.warehouse.dto;

import com.vcaggiula.warehouse.domain.Movement;

public record MovementDto(
        String id,
        String sku,
        String fromLocation,
        String toLocation,
        long quantity,
        String occurredAt
) {
    public static MovementDto from(Movement m) {
        return new MovementDto(
                m.id(),
                m.sku().value(),
                m.fromLocation(),
                m.toLocation(),
                m.quantity(),
                m.occurredAt().toString()
        );
    }
}