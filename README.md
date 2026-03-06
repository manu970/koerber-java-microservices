## Java Microservices Assignment – Inventory & Order Services

This repository contains two Spring Boot microservices that implement the Körber Java Microservices assignment:

- `inventory-service`
- `order-service`

Both use Spring Boot 3, Java 17, Spring Data JPA, H2 in-memory databases, and Liquibase for schema and sample data loading.

---

## Architecture Overview

- **Inventory Service**
  - Maintains product inventory in batches, each with an expiry date.
  - Exposes REST APIs to:
    - Read inventory batches for a product, sorted by expiry.
    - Reserve inventory when an order is placed.
  - Uses:
    - `InventoryBatch` JPA entity mapped to `inventory_batches` table.
    - `InventoryBatchRepository` for DB access.
    - A **Factory pattern** (`InventoryHandler`, `InventoryHandlerFactory`, `DefaultInventoryHandler`) to encapsulate inventory update strategies. Currently, a `RESERVE` operation is implemented that reserves from earliest-expiring batches first.
  - Database:
    - H2 in-memory (`inventorydb`).
    - Schema and data created via Liquibase on startup from:
      - `db/changelog/db.changelog-master.xml`
      - `db/changelog/001-create-inventory-table.xml`
      - `db/changelog/002-load-inventory-data.xml`
      - `db/changelog/data/inventory.csv`

- **Order Service**
  - Accepts and processes product orders.
  - Communicates with Inventory Service to reserve inventory.
  - Uses:
    - `Order` JPA entity mapped to `orders` table.
    - `OrderRepository` for DB access.
    - `InventoryClient` using `WebClient` to call Inventory Service.
  - Database:
    - H2 in-memory (`orderdb`).
    - Schema and sample order data created via Liquibase on startup from:
      - `db/changelog/db.changelog-master.xml`
      - `db/changelog/001-create-orders-table.xml`
      - `db/changelog/002-load-orders-data.xml`
      - `db/changelog/data/orders.csv`

---

## How to Build

From each service directory:

```bash
cd inventory-service
mvn clean package

cd ../order-service
mvn clean package
```

You can also run directly with `mvn spring-boot:run` (see below).

---

## How to Run the Services

### 1. Start Inventory Service

```bash
cd inventory-service
mvn spring-boot:run
```

- Runs on port **8081** (configured in `inventory-service/src/main/resources/application.yml`).
- On startup, Liquibase creates the schema and loads sample inventory batches from `inventory.csv`.

### 2. Start Order Service

In a separate terminal:

```bash
cd order-service
mvn spring-boot:run
```

- Runs on port **8082** (configured in `order-service/src/main/resources/application.yml`).
- On startup, Liquibase creates the `orders` schema and loads sample orders from `orders.csv`.
- `order-service` calls `inventory-service` using the base URL from `application.yml` (`inventory.service.url: http://localhost:8081`).

---

## REST API – Inventory Service

Base URL: `http://localhost:8081`

- **GET `/inventory/{productId}`**

  - Returns inventory batches for the given product, **sorted by expiry date**.
  - Example:

  ```json
  {
    "productId": "1001",
    "productName": "Laptop",
    "batches": [
      {
        "batchId": 1,
        "quantity": 50,
        "expiryDate": "2025-12-31"
      },
      {
        "batchId": 2,
        "quantity": 30,
        "expiryDate": "2026-03-15"
      }
    ]
  }
  ```

- **POST `/inventory/update`**

  - Reserves inventory for a product by consuming from earliest-expiring batches first.
  - Request:

  ```json
  {
    "productId": "1002",
    "quantity": 3
  }
  ```

  - Successful response:

  ```json
  {
    "productId": "1002",
    "requestedQuantity": 3,
    "reservedQuantity": 3,
    "reservedFromBatchIds": [3],
    "message": "Inventory reserved."
  }
  ```

  - If there is not enough stock, the service throws an error (`400/500` depending on default error mapping), which propagates to the caller.

---

## REST API – Order Service

Base URL: `http://localhost:8082`

- **POST `/order`**

  - Places an order and updates inventory accordingly.
  - Request:

  ```json
  {
    "productId": "1002",
    "quantity": 3
  }
  ```

  - Behaviour:
    - Calls `inventory-service` `POST /inventory/update` to reserve stock.
    - If reservation succeeds, persists an `Order` with status `"PLACED"`.
  - Response (shape aligned with the assignment example):

  ```json
  {
    "orderId": "5012",
    "productId": "1002",
    "productName": null,
    "quantity": 3,
    "status": "PLACED",
    "reservedFromBatchIds": [3],
    "message": "Order placed. Inventory reserved."
  }
  ```

  - `productName` can be populated from inventory in a future extension (left as `null` for simplicity).

---

## Testing

Both services include **unit tests** using **JUnit 5** and **Mockito**.

- Inventory Service:
  - `InventoryServiceTest` verifies that `getInventory` builds the correct `InventoryResponse` and that data is obtained in expiry-order.

- Order Service:
  - `OrderServiceTest` verifies that:
    - `InventoryClient.reserveInventory` is used to reserve stock.
    - The `Order` is persisted with status `"PLACED"`.
    - The returned `OrderResponse` contains the reserved batch IDs and success message.

Run tests with:

```bash
cd inventory-service
mvn test

cd ../order-service
mvn test
```




