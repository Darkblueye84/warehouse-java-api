package com.vcaggiula.warehouse.error;

public class ValidationException extends WarehouseException {
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR", 400);
    }
}