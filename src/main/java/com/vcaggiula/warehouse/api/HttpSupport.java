package com.vcaggiula.warehouse.api;

import com.sun.net.httpserver.HttpExchange;
import com.vcaggiula.warehouse.error.ProblemDetail;
import com.vcaggiula.warehouse.error.WarehouseException;
import com.vcaggiula.warehouse.util.Jsons;
import com.vcaggiula.warehouse.util.StructuredLog;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class HttpSupport {
    private HttpSupport() {}

    public static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = Jsons.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    public static void handleException(HttpExchange exchange, Exception e) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (e instanceof WarehouseException we) {
            sendJson(exchange, we.status(), ProblemDetail.of(we, path));
            StructuredLog.warn("request_failed", Map.of(
                    "method", exchange.getRequestMethod(),
                    "path", path,
                    "status", we.status(),
                    "code", we.code(),
                    "detail", we.getMessage()
            ));
            return;
        }
        if (e instanceof IllegalArgumentException iae) {
            sendJson(exchange, 400, ProblemDetail.of(400, "VALIDATION_ERROR", iae.getMessage(), path));
            return;
        }
        StructuredLog.error("internal_error", Map.of("path", path, "error", String.valueOf(e.getMessage())));
        sendJson(exchange, 500, ProblemDetail.of(500, "INTERNAL_ERROR", "Unexpected server error", path));
    }
}