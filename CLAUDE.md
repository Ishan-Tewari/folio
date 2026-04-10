# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

**Folio** — a Spring Boot bookstore inventory management system with MVC architecture, role-based security, and PDF invoice generation.

- Java 21, Spring Boot 3.3.4, PostgreSQL 16+, Maven 3.9+
- Thymeleaf templates + Bootstrap 5 UI
- iText 7 for PDF generation

## Prerequisites

- Java 21, Maven 3.9+, PostgreSQL 16+ running locally

```sql
CREATE ROLE postgres WITH LOGIN SUPERUSER PASSWORD 'postgres';
CREATE DATABASE folio OWNER postgres;
```

## Commands

```bash
# Build (skip tests for speed)
mvn clean package -DskipTests

# Build with tests
mvn clean package

# Run
java -jar target/folio-1.0.0.jar

# Run a single test class
mvn test -Dtest=ItemServiceImplTest

# Run all tests
mvn test
```

App runs at `http://localhost:8080`. Default credentials: `admin`/`admin123` (ADMIN) and `staff`/`staff123` (STAFF).

## Architecture

**Layers:** Controllers → Service interfaces/impls → Spring Data JPA repositories → PostgreSQL

**Package layout under `com.folio.inventory`:**
- `controller/` — 7 MVC controllers (Auth, Dashboard, Item, Invoice, Replenishment, Report, Shelf)
- `service/interfaces/` + `service/impl/` — service contracts and implementations
- `service/factory/` — `ItemFactory` (Factory pattern for Book/Stationery/Gift)
- `service/strategy/` — `PricingStrategy` / `TaxStrategy` (books = 0% GST, others = 18%)
- `service/observer/` — `InventoryEventPublisher` + listeners for low-stock/audit events
- `service/report/` — `AbstractReportGenerator` (Template Method) with three concrete generators
- `model/entity/` — JPA entities; `Item` uses SINGLE_TABLE inheritance (discriminator: `item_type`)
- `model/dto/` — DTOs for form binding
- `model/enums/` — `ItemType`, `Role`, `PaymentMethod`, `ReplenishmentStatus`
- `config/` — Spring Security config and `DataInitializer` (seeds default users)

**Item hierarchy:** abstract `Item` → `Book` (author, isbn, publisher, publicationYear), `Stationery` (brand), `Gift` (occasion) — all stored in one `items` table.

**Access control:** ADMIN can manage items, shelves, replenishment orders, and view reports. STAFF can browse inventory and create invoices. All endpoints except `/login` require authentication.

## Key Configuration

`src/main/resources/application.yml` — DB connection (`localhost:5432/folio`, user `postgres`/`postgres`), `ddl-auto: update` (schema auto-generated), SQL logging on, Thymeleaf cache off.

## Tests

Three unit test classes in `src/test/java/com/folio/inventory/` — `ItemServiceImplTest`, `InvoiceServiceImplTest`, `ReplenishmentServiceImplTest` — using JUnit 5 + Mockito with mocked repositories.
