package com.vcaggiula.warehouse.dto;

import com.vcaggiula.warehouse.domain.Reservation;

public record ReservationDto(String id, String sku, String location, long quantity, String createdAt) {
    public static ReservationDto from(Reservation r) {
        return new ReservationDto(r.id(), r.sku().value(), r.location(), r.quantity(), r.createdAt().toString());
    }
}