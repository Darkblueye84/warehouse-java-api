package com.vcaggiula.warehouse.error;

public abstract class WarehouseException extends RuntimeException {
    private final String code;
    private final int status;

    protected WarehouseException(String message, String code, int status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String code() {
        return code;
    }

    public int status() {
        return status;
    }
}