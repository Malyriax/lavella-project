# La Vella — Cafeteria Order Management Backend

**Status:** Active development (work in progress)

> Most code comments are temporarily in Russian, since it is the main language of our team (currently two people).

## About the Project

**La Vella** is an educational pet project for learning backend engineering with Spring Boot. The idea is to build an optimised ordering system for our favourite, but highly inefficient, cafeteria "La Vella" at **ETSINF**, **UPV (Universitat Politècnica de València)**.

The cafeteria has a constant **buffet** menu and a daily **lunch** with dishes that change every day. The planned system includes a cashier screen, a kitchen screen and an admin panel.

The main goal is education: learning architecture, OOP principles and writing clean code. The code is written by hand. AI is used strictly as a tutor and for small refactorings.

## Tech Stack

- **Java 25**
- **Spring Boot 4.1.0**
- **Spring Web MVC** (REST API)
- **Spring Data JPA + Hibernate**
- **H2** (in-memory database for development, migration to **PostgreSQL** planned)
- **Bean Validation**
- **Lombok**
- **Maven**

## Architecture

The project follows a classic layered architecture:

```
Controller  →  Service  →  Repository  →  Database
    ↑             ↑
   DTO      Business logic
```

```
src/main/java/com/lavella
├── controller   # REST endpoints
├── service      # Business logic
├── repository   # Spring Data JPA interfaces
├── entity       # JPA entities and enums
├── dto          # Request / response objects
└── exception    # Custom exceptions and global handler
```

- Orders are exposed through DTOs to keep the database structure hidden and avoid JSON recursion.
- Each `OrderItem` stores the price at the moment of ordering, so later price changes don't affect old orders.
- Allowed order status transitions are defined in the `OrderStatus` enum.
- Errors are handled globally and returned in a single format.

## Getting Started

```bash
./mvnw spring-boot:run      # Linux / macOS
mvnw.cmd spring-boot:run    # Windows
```

The application starts on `http://localhost:8080`. The H2 console is available at `/h2-console` (JDBC URL `jdbc:h2:mem:lavelladb`, user `sa`, empty password).

## Development Progress

- [x] Project skeleton initialized and configured for local execution
- [x] `Dish` entity, repository, service and REST controller
- [x] `Order` and `OrderItem` entities with order status logic
- [x] Order DTOs with request validation
- [x] `Order` repository, service and REST controller
- [x] Custom exceptions and global error handling
- [ ] Menu system for buffet and daily lunch
- [ ] Unit and integration tests
- [ ] Real-time order updates for the kitchen
- [ ] Migration to PostgreSQL
- [ ] Docker setup (`Dockerfile` and `docker-compose`)
- [ ] Cashier screen
- [ ] Kitchen screen
- [ ] Admin panel
- [ ] Authentication and roles
- [ ] Client app for students
