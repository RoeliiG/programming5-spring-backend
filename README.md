# RealEstateV2


## Student Information
| Field      | Value                     |
|------------|---------------------------|
| Name       | Roel Gjura                |
| Email      | roel.gjura@student.kdg.be |
| Student ID | 0172855-01                |
| Group      | ACS201                    |
| Course     | Programming 5             |

---

## Domain Entities

| Entity | Description |
|---|---|
| `Property` | A real estate listing (apartment, house, villa, commercial, penthouse). Base class using single-table inheritance. |
| `LuxuryProperty` | Extends `Property` with extra fields: pool, spa, gym, concierge service, view type, parking spots. |
| `Agent` | A real estate agent managing one or more properties. |
| `Buyer` | A buyer (individual, investor, or company) interested in one or more properties. |
| `PropertyAgent` | Explicit join entity linking a `Property` to an `Agent`. |
| `PropertyBuyer` | Explicit join entity linking a `Property` to a `Buyer`. |

---

## Tech Stack
- Java 21
- Spring Boot 4 (Web MVC, Thymeleaf, Data JPA, Validation)
- PostgreSQL 18
- Gradle

---

## Prerequisites
- Java 21+
- Docker + Docker Compose

---

## Quick Start

### 1. Clone the repository
```bash
git clone https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs201/roel.gjura/spring-backend.git
cd RealEstateV2
```

### 2. Start the database
```bash
docker-compose up
```

This starts a PostgreSQL instance on port `5050` using the credentials defined in `docker-compose.yml`.

### 3. Run the application
```bash
.\gradlew bootRun
```

The app will be available at **http://localhost:8080**.

The schema is created automatically on startup and seed data is loaded from `src/main/resources/sql/data.sql`.

### 4. Run the tests
```bash
.\gradlew test
```

---

## Database Configuration
Default connection settings (from `src/main/resources/application.properties`):

| Setting | Value |
|---|---|
| URL | `jdbc:postgresql://localhost:5050/realestate` |
| Username | `spring` |
| Password | `spring` |

---

## Project Structure
```
src/
├── main/
│   ├── java/be/kdg/realestate/
│   │   ├── business/domain/        # JPA entities & enums
│   │   ├── business/service/       # Service interfaces & implementations
│   │   ├── repository/             # Generic repository interfaces & JPA adapters
│   │   ├── presentation/           # Controllers, ViewModels, Converters, DTOs, Mappers
│   │   └── exception/              # Custom exceptions & global handler
│   └── resources/
│       ├── application.properties
│       ├── templates/              # Thymeleaf HTML templates
│       └── sql/data.sql            # Seed data
└── test/
    └── java/be/kdg/realestate/
        └── business/service/       # Unit tests (JUnit 5 + Mockito)
```

---