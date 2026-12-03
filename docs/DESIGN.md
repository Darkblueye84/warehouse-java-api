# Design

## Overview

Inventory is modeled per **SKU** with quantities split across **locations**. The service layer enforces:

- Non-negative on-hand quantities
- Moves that debit one bin and credit another atomically per SKU
- **Reservations** that reduce *available* stock without changing on-hand until fulfillment (release restores availability)

Concurrency is handled with per-SKU monitors and `ConcurrentHashMap` in the in-memory repository.

## Layers

```
api/          HTTP routing, JSON mapping
service/      StockService business rules
domain/       Sku, Stock, Movement, Reservation
persistence/  StockRepository + InMemoryStockRepository
dto/          Request/response records
error/        ProblemDetail JSON errors
```

## API errors

Errors return `application/json` bodies shaped like Problem Details (`type`, `title`, `status`, `detail`, `code`, `instance`). Typical codes:

| HTTP | code | When |
|------|------|------|
| 400 | VALIDATION_ERROR | Bad input |
| 404 | NOT_FOUND | Unknown SKU or reservation |
| 409 | INSUFFICIENT_STOCK | Move/reserve/upsert would violate availability |

## Logging

Structured one-line JSON logs (`ts`, `event`, fields…) via `java.util.logging` for request lifecycle events (`server_started`, `stock_move`, `reservation_created`, etc.).

## Future work

- JDBC repository backing the same `StockRepository` interface
- OpenAPI description generated from handlers
- Metrics middleware (latency histograms per route)