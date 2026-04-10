# Folio — Inventory Management System

A full-featured bookstore inventory management system built with Spring Boot. Folio handles books, stationery, and gift items, and provides invoicing, stock replenishment tracking, and business reports — all behind a role-based web interface.

---

## Features

- **Item management** — Add, edit, deactivate, and search Books, Stationery, and Gift items; type-specific fields per category
- **Shelf & category management** — Organise items across physical shelves with capacity tracking
- **Invoicing** — Create customer invoices with live item search, dynamic line items, automatic stock deduction, and PDF download
- **Tax engine** — Books are tax-exempt (0% GST); all other items attract 18% GST; discount pricing strategy also available
- **Replenishment orders** — Raise supplier orders; delivery confirmation automatically restocks items
- **Reports** — Low-stock report, sales report (by date range), and inventory valuation report
- **Low-stock alerts** — Real-time in-memory alert list surfaced on the dashboard whenever stock drops to or below the threshold
- **Audit log** — Every stock change is logged to the application console via the Observer pattern
- **Role-based access** — `ADMIN` can manage everything; `STAFF` can view items and create invoices
- **Error pages** — Custom pages for 404, 400, 403, and 500 scenarios

---

## Design Patterns

| Pattern | Where used |
|---|---|
| **Factory** | `ItemFactory` — creates `Book`, `Stationery`, or `Gift` from a single DTO |
| **Strategy** | `PricingStrategy` / `TaxStrategy` — swappable pricing and tax calculation per item type |
| **Observer** | `InventoryEventPublisher` + `LowStockListener` / `AuditLogListener` — decoupled stock-change events |
| **Template Method** | `AbstractReportGenerator` — defines the report pipeline; concrete subclasses supply the data |

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.x |
| ORM | Spring Data JPA / Hibernate 6.x |
| Security | Spring Security 6.x (form login, BCrypt) |
| Templating | Thymeleaf 3.1.x + Bootstrap 5 (CDN) |
| Database | PostgreSQL 16+ |
| PDF | iText 7.2.5 |
| Build | Maven 3.9+ |
| Utilities | Lombok |

---

## Prerequisites

- **Java 21** (`java -version` should show 21.x)
- **Maven 3.9+** (`mvn -version`)
- **PostgreSQL 16+** running locally

### macOS (Homebrew)

```bash
brew install openjdk@21 maven postgresql@16
brew services start postgresql@16
```

---

## Database Setup

Connect to PostgreSQL as a superuser and run:

```sql
CREATE ROLE postgres WITH LOGIN SUPERUSER PASSWORD 'postgres';
CREATE DATABASE folio OWNER postgres;
```

> If you already have a `postgres` superuser, just create the `folio` database.

---

## Running the Application

```bash
# Clone the repository
git clone https://github.com/Ishan-Tewari/folio.git
cd folio

# Build (skip tests for a quick start)
JAVA_HOME=/opt/homebrew/opt/openjdk@21 mvn clean package -DskipTests

# Run
JAVA_HOME=/opt/homebrew/opt/openjdk@21 java -jar target/folio-1.0.0.jar
```

The app starts on **http://localhost:8080**.

> On Linux or if Java 21 is your system default, `JAVA_HOME` override is not needed.

---

## Default Credentials

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `staff` | `staff123` | STAFF |

Seed data (categories, shelves, items) is loaded automatically on first startup via `DataInitializer`.

---

## Project Structure

```
src/main/java/com/folio/inventory/
├── config/
│   ├── SecurityConfig.java          # Spring Security filter chain & authorization rules
│   └── DataInitializer.java         # Seed data on startup
├── controller/                      # MVC controllers for each feature area
├── exception/                       # Custom exceptions + GlobalExceptionHandler
├── model/
│   ├── entity/                      # JPA entities (Item hierarchy uses SINGLE_TABLE)
│   ├── dto/                         # Data transfer objects
│   └── enums/                       # Role, ItemType, PaymentMethod, ReplenishmentStatus
├── repository/                      # Spring Data JPA repositories
└── service/
    ├── interfaces/                  # Service contracts
    ├── impl/                        # Service implementations
    ├── factory/                     # ItemFactory
    ├── observer/                    # InventoryEvent, publisher, listeners
    ├── report/                      # AbstractReportGenerator + 3 concrete generators
    └── strategy/                    # PricingStrategy, TaxStrategy + implementations

src/main/resources/
├── application.yml                  # App configuration
└── templates/                       # Thymeleaf HTML templates
    ├── layout.html                  # Shared layout (header, sidebar, footer)
    ├── auth/, dashboard/, items/
    ├── invoices/, replenishment/
    ├── reports/, shelves/, error/

src/main/resources/static/
├── css/style.css                    # Stock colour coding, layout polish
└── js/invoice.js                    # Debounced item search, dynamic invoice table
```

---

## URL Reference

| URL | Access | Description |
|---|---|---|
| `/login` | Public | Login page |
| `/dashboard` | All | Overview — stats, low-stock alerts, recent invoices |
| `/items` | All | Item list with search |
| `/items/add` | ADMIN | Add new item |
| `/items/{id}/edit` | ADMIN | Edit item |
| `/shelves` | All | Shelf list |
| `/shelves/manage` | ADMIN | Add / edit shelves |
| `/invoices` | All | Invoice list |
| `/invoices/create` | All | Create invoice with live item search |
| `/invoices/{id}` | All | View invoice |
| `/invoices/{id}/pdf` | All | Download invoice PDF |
| `/replenishment` | All | Replenishment order list |
| `/replenishment/create` | ADMIN | Raise new replenishment order |
| `/replenishment/{id}/track` | All | Track order with status timeline |
| `/reports` | ADMIN | Report index |
| `/reports/low-stock` | ADMIN | Items at or below threshold |
| `/reports/sales` | ADMIN | Sales by date range |
| `/reports/valuation` | ADMIN | Inventory valuation (qty × price) |

---

## Configuration

Key settings in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/folio
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update        # change to 'validate' in production
```

---

## Running Tests

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@21 mvn test
```

Unit tests cover `ItemServiceImpl`, `InvoiceServiceImpl`, and `ReplenishmentServiceImpl` using Mockito.

---

## Extending the System

- **New item type** — add 1 entity, 1 `ItemType` enum value, 1 `ItemFactory` case, 2 templates
- **New pricing rule** — implement `PricingStrategy`, inject where needed
- **New report** — subclass `AbstractReportGenerator<T>`, add a service method and controller endpoint
- **New event handler** — add `@Component` with `@EventListener(InventoryEvent.class)`
