package com.vcaggiula.warehouse.dto;

public record ReservationRequest(String sku, String location, long quantity) {}