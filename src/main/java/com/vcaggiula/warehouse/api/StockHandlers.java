package com.vcaggiula.warehouse.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.vcaggiula.warehouse.domain.Sku;
import com.vcaggiula.warehouse.dto.MoveStockRequest;
import com.vcaggiula.warehouse.dto.MovementDto;
import com.vcaggiula.warehouse.dto.ReservationDto;
import com.vcaggiula.warehouse.dto.ReservationRequest;
import com.vcaggiula.warehouse.dto.StockDto;
import com.vcaggiula.warehouse.dto.UpsertStockRequest;
import com.vcaggiula.warehouse.error.ValidationException;
import com.vcaggiula.warehouse.service.StockService;
import com.vcaggiula.warehouse.util.StructuredLog;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class StockHandlers {
    private final StockService stockService;

    public StockHandlers(StockService stockService) {
        this.stockService = stockService;
    }

    public HttpHandler health() {
        return exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                return;
            }
            HttpSupport.sendJson(exchange, 200, Map.of("status", "ok", "service", "warehouse-java-api"));
        };
    }

    public HttpHandler listStock() {
        return exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                return;
            }
            try {
                List<StockDto> dtos = stockService.listStock().stream()
                        .map(s -> StockDto.from(s, stockService.reservedForSku(s.sku())))
                        .toList();
                HttpSupport.sendJson(exchange, 200, dtos);
            } catch (Exception e) {
                HttpSupport.handleException(exchange, e);
            }
        };
    }

    public HttpHandler stockBySku() {
        return exchange -> {
            try {
                String skuRaw = Router.pathParam(exchange, "sku");
                Sku sku = Sku.of(skuRaw);
                String method = exchange.getRequestMethod();
                if ("GET".equalsIgnoreCase(method)) {
                    var stock = stockService.getStock(sku);
                    HttpSupport.sendJson(exchange, 200, StockDto.from(stock, stockService.reservedForSku(sku)));
                } else if ("PUT".equalsIgnoreCase(method)) {
                    String body = HttpSupport.readBody(exchange);
                    UpsertStockRequest req = body.isBlank()
                            ? null
                            : com.vcaggiula.warehouse.util.Jsons.fromJson(body, UpsertStockRequest.class);
                    if (req == null) {
                        throw new ValidationException("Request body required");
                    }
                    var stock = applyUpsert(sku, req);
                    StructuredLog.info("stock_upsert", Map.of("sku", sku.value()));
                    HttpSupport.sendJson(exchange, 200, StockDto.from(stock, stockService.reservedForSku(sku)));
                } else {
                    HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                }
            } catch (Exception e) {
                HttpSupport.handleException(exchange, e);
            }
        };
    }

    public HttpHandler moveStock() {
        return exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                return;
            }
            try {
                Sku sku = Sku.of(Router.pathParam(exchange, "sku"));
                MoveStockRequest req = com.vcaggiula.warehouse.util.Jsons.fromJson(
                        HttpSupport.readBody(exchange), MoveStockRequest.class);
                if (req.fromLocation() == null || req.toLocation() == null) {
                    throw new ValidationException("fromLocation and toLocation are required");
                }
                var movement = stockService.moveStock(sku, req.fromLocation(), req.toLocation(), req.quantity());
                StructuredLog.info("stock_move", Map.of(
                        "sku", sku.value(),
                        "from", req.fromLocation(),
                        "to", req.toLocation(),
                        "qty", req.quantity()
                ));
                HttpSupport.sendJson(exchange, 201, MovementDto.from(movement));
            } catch (Exception e) {
                HttpSupport.handleException(exchange, e);
            }
        };
    }

    public HttpHandler reservations() {
        return exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                return;
            }
            try {
                ReservationRequest req = com.vcaggiula.warehouse.util.Jsons.fromJson(
                        HttpSupport.readBody(exchange), ReservationRequest.class);
                if (req.sku() == null || req.sku().isBlank()) {
                    throw new ValidationException("sku is required");
                }
                Sku sku = Sku.of(req.sku());
                if (req.location() == null || req.location().isBlank()) {
                    throw new ValidationException("location is required");
                }
                var reservation = stockService.createReservation(sku, req.location(), req.quantity());
                StructuredLog.info("reservation_created", Map.of(
                        "id", reservation.id(),
                        "sku", sku.value(),
                        "qty", req.quantity()
                ));
                HttpSupport.sendJson(exchange, 201, ReservationDto.from(reservation));
            } catch (Exception e) {
                HttpSupport.handleException(exchange, e);
            }
        };
    }

    public HttpHandler reservationById() {
        return exchange -> {
            if (!"DELETE".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                return;
            }
            try {
                String id = Router.pathParam(exchange, "id");
                stockService.releaseReservation(id);
                StructuredLog.info("reservation_released", Map.of("id", id));
                exchange.sendResponseHeaders(204, -1);
            } catch (Exception e) {
                HttpSupport.handleException(exchange, e);
            }
        };
    }

    public HttpHandler movements() {
        return exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpSupport.sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
                return;
            }
            try {
                List<MovementDto> dtos = stockService.listMovements().stream().map(MovementDto::from).collect(Collectors.toList());
                HttpSupport.sendJson(exchange, 200, dtos);
            } catch (Exception e) {
                HttpSupport.handleException(exchange, e);
            }
        };
    }

    private com.vcaggiula.warehouse.domain.Stock applyUpsert(Sku sku, UpsertStockRequest req) {
        if (req.locations() != null && !req.locations().isEmpty()) {
            return stockService.setStockLevels(sku, new HashMap<>(req.locations()));
        }
        if (req.location() != null && req.quantity() != null) {
            return stockService.upsertStock(sku, req.location(), req.quantity());
        }
        throw new ValidationException("Provide location+quantity or locations map");
    }
}