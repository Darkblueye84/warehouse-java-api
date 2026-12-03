package com.vcaggiula.warehouse;

import com.sun.net.httpserver.HttpServer;
import com.vcaggiula.warehouse.api.Router;
import com.vcaggiula.warehouse.api.StockHandlers;
import com.vcaggiula.warehouse.persistence.InMemoryStockRepository;
import com.vcaggiula.warehouse.service.StockService;
import com.vcaggiula.warehouse.util.StructuredLog;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.Executors;

public final class App {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        var repository = new InMemoryStockRepository();
        var service = new StockService(repository);
        var handlers = new StockHandlers(service);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        Router router = new Router();
        router.get("/health", handlers.health());
        router.get("/stock", handlers.listStock());
        router.get("/stock/{sku}", handlers.stockBySku());
        router.put("/stock/{sku}", handlers.stockBySku());
        router.post("/stock/{sku}/move", handlers.moveStock());
        router.post("/reservations", handlers.reservations());
        router.delete("/reservations/{id}", handlers.reservationById());
        router.get("/movements", handlers.movements());
        router.attach(server);

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        StructuredLog.info("server_started", Map.of("port", port));
        System.out.println("warehouse-java-api listening on http://0.0.0.0:" + port);
    }
}