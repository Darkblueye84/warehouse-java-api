package com.vcaggiula.warehouse.dto;

public record MoveStockRequest(String fromLocation, String toLocation, long quantity) {}