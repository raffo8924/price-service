# 💰 Prices API Service

Backend service to retrieve the **applicable price** for a given **product**, **brand**, and **application date**, following the rules defined in the Pricing Code Challenge.

This project focuses on **clean design**, **business correctness**, and **testability**, using modern Java and Spring Boot.

---

## 🧭 Scope

- Retrieve the applicable price for a product at a given date
- Apply pricing rules based on:
    - date ranges
    - brand
    - product
    - priority
- Expose a REST API using **API First (OpenAPI)**
- Ensure correctness with **unit, integration, and acceptance tests**
- Run locally or via **Docker / Docker Compose**

---

## 🏗️ Architecture

The project follows **Clean Architecture / Hexagonal Architecture** principles.

```
src/main/java/com/madrigal/prices
├── domain
│   ├── model              → Domain entities (Price)
│   ├── service            → Business rules (PriceSelectionPolicy)
│   └── exception          → Domain exceptions
│
├── application
│   ├── dto                → Input / Output DTOs
│   ├── port
│   │   ├── in             → Use case interfaces
│   │   └── out            → Repository ports
│   └── usecase            → Application services
│
├── adapters
│   ├── in
│   │   └── rest            → REST controllers (OpenAPI)
│   └── out
│       └── persistence    → JPA adapters
│
└── infrastructure
    └── persistence
        ├── entity          → JPA entities
        └── repository      → Spring Data repositories
```

### Architectural Principles
- Clean Architecture
- Separation of concerns
- Dependency inversion via ports
- Domain independent from frameworks
- Business rules isolated and fully testable
- API First using OpenAPI Generator

---

## 💡 Pricing Rules

A price is **applicable** if:

1. `applicationDate` is between `startDate` and `endDate`
2. `productId` and `brandId` match
3. If multiple prices apply, the one with the **highest priority** is selected

```
Higher priority value = higher precedence
```

If no price applies, a `PRICE_NOT_FOUND` error is returned.

---

## 🔁 Price Selection Flow

```
Request
  ↓
Repository: find applicable prices
  ↓
Domain policy: select highest priority
  ↓
Return selected price
```

The selection logic is encapsulated in the **domain layer**, independent of infrastructure.

---

## 🚀 Running the Project

### Requirements
- Java 21
- Maven 3.9+
- Docker (optional)

---

### ▶️ Run Locally (without Docker)

```bash
mvn clean spring-boot:run
```

Service will be available at:

```
http://localhost:8080
```

The database is **H2 in-memory** and initialized automatically using `data.sql`.

---

### 🐳 Run with Docker Compose

Build, test, and start the service:

```bash
docker compose up --build
```

Stop containers:

```bash
docker compose down
```

---

## 🧪 Testing Strategy

The project includes **three testing levels**.

---

### ✅ Unit Tests
- Domain logic (`PriceSelectionPolicy`)
- Application use cases
- Adapter mapping logic

Run:

```bash
mvn test
```

---

### 🔗 Integration Tests
- Full Spring context
- Real H2 database
- Real repositories and services

Executed using **Failsafe**:

```bash
mvn verify
```

---

### 🥋 Acceptance Tests (Karate)

Karate tests validate the API as a **black box**, using real HTTP calls.

They cover the **five scenarios required by the Code Challenge**.

Run together with all tests:

```bash
mvn verify
```

---

## 📬 API (OpenAPI)

### Endpoint

```
GET /prices
```

### Query Parameters

| Name | Type | Required |
|---|---|---|
| applicationDate | date-time | yes |
| productId | long | yes |
| brandId | long | yes |

---

## 📄 Example Response

```json
{
  "productId": 35455,
  "brandId": 1,
  "priceList": 2,
  "startDate": "2020-06-14T15:00:00Z",
  "endDate": "2020-06-14T18:30:00Z",
  "price": 25.45,
  "currency": "EUR"
}
```

---

## 🧪 Manual Testing (curl)

### Test 1 – 2020-06-14 10:00:00
```bash
curl "http://localhost:8080/prices?applicationDate=2020-06-14T10:00:00Z&productId=35455&brandId=1"
```

### Test 2 – 2020-06-14 16:00:00
```bash
curl "http://localhost:8080/prices?applicationDate=2020-06-14T16:00:00Z&productId=35455&brandId=1"
```

### Test 3 – 2020-06-14 21:00:00
```bash
curl "http://localhost:8080/prices?applicationDate=2020-06-14T21:00:00Z&productId=35455&brandId=1"
```

### Test 4 – 2020-06-15 10:00:00
```bash
curl "http://localhost:8080/prices?applicationDate=2020-06-15T10:00:00Z&productId=35455&brandId=1"
```

### Test 5 – 2020-06-16 21:00:00
```bash
curl "http://localhost:8080/prices?applicationDate=2020-06-16T21:00:00Z&productId=35455&brandId=1"
```

### No applicable price (404)
```bash
curl -i "http://localhost:8080/prices?applicationDate=2019-01-01T00:00:00Z&productId=35455&brandId=1"
```

---

## 📄 Data Initialization

- Database: **H2 (in-memory)**
- Initial data loaded from:

```
src/main/resources/data.sql
```

Loaded automatically on application startup.

---

## ✅ Run Everything (One Command)

```bash
mvn clean verify
```

This executes:
- unit tests
- integration tests
- Karate acceptance tests

---

## 📌 Notes

- The project prioritizes **clarity, correctness, and testability**
- Docker is optional
- The design allows easy extension to other persistence engines