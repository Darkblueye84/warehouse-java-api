package com.vcaggiula.warehouse.dto;

import java.util.Map;

public record UpsertStockRequest(String location, Long quantity, Map<String, Long> locations) {}