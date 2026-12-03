package com.vcaggiula.warehouse.error;

import java.util.Map;

public record ProblemDetail(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        String code,
        Map<String, Object> extensions
) {
    public static ProblemDetail of(WarehouseException ex, String instance) {
        return new ProblemDetail(
                "about:blank",
                titleFor(ex),
                ex.status(),
                ex.getMessage(),
                instance,
                ex.code(),
                null
        );
    }

    public static ProblemDetail of(int status, String code, String detail, String instance) {
        return new ProblemDetail(
                "about:blank",
                defaultTitle(status),
                status,
                detail,
                instance,
                code,
                null
        );
    }

    private static String titleFor(WarehouseException ex) {
        return defaultTitle(ex.status());
    }

    private static String defaultTitle(int status) {
        return switch (status) {
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 409 -> "Conflict";
            case 422 -> "Unprocessable Entity";
            default -> "Error";
        };
    }
}