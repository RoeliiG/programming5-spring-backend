# RealEstateV2

Spring Boot web app for managing real estate properties, agents, and buyers.

## Tech Stack
- Java 21
- Spring Boot 4 (Web MVC, Thymeleaf, Data JPA, Validation)
- PostgreSQL
- Gradle

## Prerequisites
- Java 21+
- Docker (recommended for PostgreSQL)

## Quick Start
1) Start the database:
```powershell
docker compose up -d
```

2) Run the app:
```powershell
.\gradlew bootRun
```

3) Open the app:
- http://localhost:8080

## Database
Default connection (from `src/main/resources/application.properties`):
- URL: `jdbc:postgresql://localhost:5050/realestate`
- User: `spring`
- Password: `spring`

Schema is created on startup and seed data is loaded from `src/main/resources/sql/data.sql`.

## Tests
```powershell
.\gradlew test
```

## Project Structure
- `src/main/java` application source
- `src/main/resources/templates` Thymeleaf views
- `src/main/resources/static` CSS
- `src/main/resources/sql` seed data
