package com.vcaggiula.warehouse.dto;

import com.vcaggiula.warehouse.domain.Stock;

import java.util.Map;

public record StockDto(String sku, Map<String, Long> locations, long total, Map<String, Long> reserved) {
    public static StockDto from(Stock stock, Map<String, Long> reserved) {
        long total = stock.totalQuantity();
        return new StockDto(stock.sku().value(), stock.quantitiesByLocation(), total, reserved);
    }
}