# warehouse-java-api

Java 17 warehouse inventory HTTP API built on the JDK `HttpServer` with layered packages (domain, service, persistence, API, DTOs) and RFC 7807–style JSON error bodies.

## Quick start

```bash
mvn -q package
PORT=8080 java -jar target/warehouse-java-api-0.1.0.jar
```

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/health` | Liveness |
| GET | `/stock` | List all SKUs |
| GET | `/stock/{sku}` | One SKU |
| PUT | `/stock/{sku}` | Upsert quantities |
| POST | `/stock/{sku}/move` | Move between locations |
| POST | `/reservations` | Reserve stock |
| DELETE | `/reservations/{id}` | Release reservation |
| GET | `/movements` | Movement audit log |

### curl examples

```bash
curl -s http://localhost:8080/health

curl -s -X PUT http://localhost:8080/stock/WIDGET-1 \
  -H 'Content-Type: application/json' \
  -d '{"location":"A1","quantity":100}'

curl -s -X PUT http://localhost:8080/stock/WIDGET-1 \
  -H 'Content-Type: application/json' \
  -d '{"locations":{"A1":80,"B2":20}}'

curl -s http://localhost:8080/stock/WIDGET-1

curl -s -X POST http://localhost:8080/stock/WIDGET-1/move \
  -H 'Content-Type: application/json' \
  -d '{"fromLocation":"A1","toLocation":"B2","quantity":15}'

curl -s -X POST http://localhost:8080/reservations \
  -H 'Content-Type: application/json' \
  -d '{"sku":"WIDGET-1","location":"A1","quantity":10}'

curl -s http://localhost:8080/movements

curl -s -X DELETE http://localhost:8080/reservations/<reservation-id>
```

## Development

```bash
make test
make run
```

Docker (after `mvn package`):

```bash
make docker
docker run --rm -p 8080:8080 warehouse-java-api:local
```

## Design

See [docs/DESIGN.md](docs/DESIGN.md).

## License

MIT — see [LICENSE](LICENSE).