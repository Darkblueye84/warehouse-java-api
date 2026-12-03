package com.vcaggiula.warehouse.persistence;

import com.vcaggiula.warehouse.domain.Movement;
import com.vcaggiula.warehouse.domain.Reservation;
import com.vcaggiula.warehouse.domain.Sku;
import com.vcaggiula.warehouse.domain.Stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryStockRepository implements StockRepository {
    private final ConcurrentHashMap<String, Stock> stocks = new ConcurrentHashMap<>();
    private final List<Movement> movements = Collections.synchronizedList(new ArrayList<>());
    private final ConcurrentHashMap<String, Reservation> reservations = new ConcurrentHashMap<>();

    @Override
    public Optional<Stock> findBySku(Sku sku) {
        return Optional.ofNullable(stocks.get(sku.value()));
    }

    @Override
    public List<Stock> findAll() {
        return List.copyOf(stocks.values());
    }

    @Override
    public void save(Stock stock) {
        stocks.put(stock.sku().value(), stock);
    }

    @Override
    public void recordMovement(Movement movement) {
        movements.add(movement);
    }

    @Override
    public List<Movement> listMovements() {
        synchronized (movements) {
            return List.copyOf(movements);
        }
    }

    @Override
    public void saveReservation(Reservation reservation) {
        reservations.put(reservation.id(), reservation);
    }

    @Override
    public Optional<Reservation> findReservation(String id) {
        return Optional.ofNullable(reservations.get(id));
    }

    @Override
    public void deleteReservation(String id) {
        reservations.remove(id);
    }

    @Override
    public List<Reservation> listReservations() {
        return List.copyOf(reservations.values());
    }
}