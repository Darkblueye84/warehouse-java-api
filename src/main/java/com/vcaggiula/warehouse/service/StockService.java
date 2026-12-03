package com.vcaggiula.warehouse.service;

import com.vcaggiula.warehouse.domain.Movement;
import com.vcaggiula.warehouse.domain.Reservation;
import com.vcaggiula.warehouse.domain.Sku;
import com.vcaggiula.warehouse.domain.Stock;
import com.vcaggiula.warehouse.error.InsufficientStockException;
import com.vcaggiula.warehouse.error.NotFoundException;
import com.vcaggiula.warehouse.error.ValidationException;
import com.vcaggiula.warehouse.persistence.StockRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class StockService {
    private final StockRepository repository;
    private final ConcurrentHashMap<String, Object> skuLocks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> reserved = new ConcurrentHashMap<>();

    public StockService(StockRepository repository) {
        this.repository = repository;
    }

    public List<Stock> listStock() {
        return repository.findAll();
    }

    public Stock getStock(Sku sku) {
        return repository.findBySku(sku).orElseThrow(() -> new NotFoundException("Stock not found for SKU: " + sku));
    }

    public Stock upsertStock(Sku sku, String location, long quantity) {
        if (location == null || location.isBlank()) {
            throw new ValidationException("location is required");
        }
        if (quantity < 0) {
            throw new ValidationException("quantity must be non-negative");
        }
        synchronized (lockFor(sku)) {
            Stock stock = repository.findBySku(sku).orElseGet(() -> new Stock(sku));
            long reservedHere = reservedQty(sku, location);
            if (quantity < reservedHere) {
                throw new InsufficientStockException(
                        "Cannot set quantity below reserved amount (" + reservedHere + ") at " + location);
            }
            stock.setQuantity(location, quantity);
            repository.save(stock);
            return stock;
        }
    }

    public Stock setStockLevels(Sku sku, Map<String, Long> levels) {
        if (levels == null || levels.isEmpty()) {
            throw new ValidationException("At least one location quantity is required");
        }
        synchronized (lockFor(sku)) {
            Stock stock = repository.findBySku(sku).orElseGet(() -> new Stock(sku));
            for (Map.Entry<String, Long> e : levels.entrySet()) {
                String location = e.getKey();
                long quantity = e.getValue() != null ? e.getValue() : 0;
                if (location == null || location.isBlank()) {
                    throw new ValidationException("location is required");
                }
                if (quantity < 0) {
                    throw new ValidationException("quantity must be non-negative");
                }
                long reservedHere = reservedQty(sku, location);
                if (quantity < reservedHere) {
                    throw new InsufficientStockException(
                            "Cannot set quantity below reserved amount at " + location);
                }
                stock.setQuantity(location, quantity);
            }
            repository.save(stock);
            return stock;
        }
    }

    public Movement moveStock(Sku sku, String fromLocation, String toLocation, long quantity) {
        if (quantity <= 0) {
            throw new ValidationException("quantity must be positive");
        }
        synchronized (lockFor(sku)) {
            Stock stock = repository.findBySku(sku).orElseThrow(
                    () -> new NotFoundException("Stock not found for SKU: " + sku));
            long available = availableAt(stock, sku, fromLocation);
            if (available < quantity) {
                throw new InsufficientStockException(
                        "Insufficient available stock at " + fromLocation + ": need " + quantity + ", have " + available);
            }
            stock.addQuantity(fromLocation, -quantity);
            stock.addQuantity(toLocation, quantity);
            repository.save(stock);
            Movement movement = new Movement(sku, fromLocation, toLocation, quantity);
            repository.recordMovement(movement);
            return movement;
        }
    }

    public Reservation createReservation(Sku sku, String location, long quantity) {
        if (quantity <= 0) {
            throw new ValidationException("quantity must be positive");
        }
        synchronized (lockFor(sku)) {
            Stock stock = repository.findBySku(sku).orElseThrow(
                    () -> new NotFoundException("Stock not found for SKU: " + sku));
            long available = availableAt(stock, sku, location);
            if (available < quantity) {
                throw new InsufficientStockException(
                        "Insufficient available stock at " + location + ": need " + quantity + ", have " + available);
            }
            String key = reservedKey(sku, location);
            reserved.merge(key, quantity, Long::sum);
            Reservation reservation = new Reservation(sku, location, quantity);
            repository.saveReservation(reservation);
            return reservation;
        }
    }

    public void releaseReservation(String reservationId) {
        Reservation reservation = repository.findReservation(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));
        Sku sku = reservation.sku();
        synchronized (lockFor(sku)) {
            String key = reservedKey(sku, reservation.location());
            long current = reserved.getOrDefault(key, 0L);
            if (current < reservation.quantity()) {
                throw new IllegalStateException("Reserved quantity inconsistent for " + reservationId);
            }
            long next = current - reservation.quantity();
            if (next == 0) {
                reserved.remove(key);
            } else {
                reserved.put(key, next);
            }
            repository.deleteReservation(reservationId);
        }
    }

    public List<Movement> listMovements() {
        return repository.listMovements();
    }

    public Map<String, Long> reservedForSku(Sku sku) {
        Map<String, Long> out = new HashMap<>();
        String prefix = sku.value() + "\0";
        reserved.forEach((k, v) -> {
            if (k.startsWith(prefix)) {
                out.put(k.substring(prefix.length()), v);
            }
        });
        return out;
    }

  public long availableAt(Sku sku, String location) {
    Stock stock = repository.findBySku(sku).orElseThrow(
        () -> new NotFoundException("Stock not found for SKU: " + sku));
    return availableAt(stock, sku, location);
  }

    private long availableAt(Stock stock, Sku sku, String location) {
        return stock.quantityAt(location) - reservedQty(sku, location);
    }

    private long reservedQty(Sku sku, String location) {
        return reserved.getOrDefault(reservedKey(sku, location), 0L);
    }

    private static String reservedKey(Sku sku, String location) {
        return sku.value() + "\0" + location.trim();
    }

    private Object lockFor(Sku sku) {
        return skuLocks.computeIfAbsent(sku.value(), k -> new Object());
    }
}