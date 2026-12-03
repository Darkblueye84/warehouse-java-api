package com.vcaggiula.warehouse.service;

import com.vcaggiula.warehouse.domain.Sku;
import com.vcaggiula.warehouse.error.InsufficientStockException;
import com.vcaggiula.warehouse.error.NotFoundException;
import com.vcaggiula.warehouse.persistence.InMemoryStockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockServiceTest {
    private StockService service;

    @BeforeEach
    void setUp() {
        service = new StockService(new InMemoryStockRepository());
    }

    @Test
    void upsertAndReadStock() {
        Sku sku = Sku.of("WIDGET-1");
        service.upsertStock(sku, "A1", 100);
        assertEquals(100, service.getStock(sku).quantityAt("A1"));
    }

    @Test
    void moveBetweenLocations() {
        Sku sku = Sku.of("WIDGET-2");
        service.upsertStock(sku, "A1", 50);
        service.upsertStock(sku, "B2", 0);
        service.moveStock(sku, "A1", "B2", 20);
        assertEquals(30, service.getStock(sku).quantityAt("A1"));
        assertEquals(20, service.getStock(sku).quantityAt("B2"));
        assertEquals(1, service.listMovements().size());
    }

    @Test
    void moveFailsWhenInsufficient() {
        Sku sku = Sku.of("WIDGET-3");
        service.upsertStock(sku, "A1", 5);
        assertThrows(InsufficientStockException.class, () -> service.moveStock(sku, "A1", "B2", 10));
    }

    @Test
    void reservationReducesAvailability() {
        Sku sku = Sku.of("WIDGET-4");
        service.upsertStock(sku, "A1", 10);
        var res = service.createReservation(sku, "A1", 4);
        assertEquals(6, service.availableAt(sku, "A1"));
        service.releaseReservation(res.id());
        assertEquals(10, service.availableAt(sku, "A1"));
    }

    @Test
    void reservationFailsWhenInsufficient() {
        Sku sku = Sku.of("WIDGET-5");
        service.upsertStock(sku, "A1", 3);
        assertThrows(InsufficientStockException.class, () -> service.createReservation(sku, "A1", 5));
    }

    @Test
    void cannotReduceBelowReserved() {
        Sku sku = Sku.of("WIDGET-6");
        service.upsertStock(sku, "A1", 10);
        service.createReservation(sku, "A1", 8);
        assertThrows(InsufficientStockException.class, () -> service.upsertStock(sku, "A1", 5));
    }

    @Test
    void getMissingSkuThrows() {
        assertThrows(NotFoundException.class, () -> service.getStock(Sku.of("MISSING")));
    }
}