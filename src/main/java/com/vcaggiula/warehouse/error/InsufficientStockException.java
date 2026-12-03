package com.vcaggiula.warehouse.error;

public class InsufficientStockException extends WarehouseException {
    public InsufficientStockException(String message) {
        super(message, "INSUFFICIENT_STOCK", 409);
    }
}