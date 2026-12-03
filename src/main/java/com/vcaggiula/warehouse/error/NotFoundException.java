package com.vcaggiula.warehouse.error;

public class NotFoundException extends WarehouseException {
    public NotFoundException(String message) {
        super(message, "NOT_FOUND", 404);
    }
}