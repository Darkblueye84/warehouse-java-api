package com.vcaggiula.warehouse.persistence;

import com.vcaggiula.warehouse.domain.Movement;
import com.vcaggiula.warehouse.domain.Reservation;
import com.vcaggiula.warehouse.domain.Sku;
import com.vcaggiula.warehouse.domain.Stock;

import java.util.List;
import java.util.Optional;

public interface StockRepository {
    Optional<Stock> findBySku(Sku sku);

    List<Stock> findAll();

    void save(Stock stock);

    void recordMovement(Movement movement);

    List<Movement> listMovements();

    void saveReservation(Reservation reservation);

    Optional<Reservation> findReservation(String id);

    void deleteReservation(String id);

    List<Reservation> listReservations();
}