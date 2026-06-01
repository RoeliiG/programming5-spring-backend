# RealEstateV2

## Student Information

| Field      | Value                     |
| ---------- | ------------------------- |
| Name       | Roel Gjura                |
| Email      | roel.gjura@student.kdg.be |
| Student ID | 0172855-01                |
| Group      | ACS201                    |
| Course     | Programming 5             |

---

## Domain Entities

| Entity           | Description                                                                                                        |
| ---------------- | ------------------------------------------------------------------------------------------------------------------ |
| `Property`       | A real estate listing (apartment, house, villa, commercial, penthouse). Base class using single-table inheritance. |
| `LuxuryProperty` | Extends `Property` with extra fields: pool, spa, gym, concierge service, view type, parking spots.                 |
| `Agent`          | A real estate agent managing one or more properties.                                                               |
| `Buyer`          | A buyer (individual, investor, or company) interested in one or more properties.                                   |
| `PropertyAgent`  | Explicit join entity linking a `Property` to an `Agent`.                                                           |
| `PropertyBuyer`  | Explicit join entity linking a `Property` to a `Buyer`.                                                            |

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

The frontend (JavaScript + SCSS) is an **embedded webpack project**. The generated bundles under
`src/main/resources/static/` are committed, so `./gradlew bootRun` works without Node. If you change
anything under `src/main/js` or `src/main/scss`, rebuild them:

```bash
npm install      # once
npm run build    # rebuild bundles into src/main/resources/static
npm run lint     # ESLint
npm run fmt      # format with dprint
```

### 4. Run the tests

Tests run against a **separate** PostgreSQL database so they never touch dev/prod data. Start it once, then run the suite:

```bash
docker-compose -f docker-compose.test.yml up -d
.\gradlew test
```

The test database runs on port `5051` (`realestate-test`, user/password `springtest`). No extra flag is needed: every integration test is annotated `@ActiveProfiles("test")`, so `./gradlew test` automatically uses `src/test/resources/application-test.properties`.

**Spring profiles**

| Profile     | Config file                   | Purpose                                                                                                                                            |
| ----------- | ----------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| _(default)_ | `application.properties`      | Dev/prod: DB on `5050`, schema created and seeded from `sql/data.sql`.                                                                             |
| `test`      | `application-test.properties` | Tests: throwaway DB on `5051`, `ddl-auto=create-drop`, **no** seeding (`spring.sql.init.mode=never`). Tests build their own data via `TestHelper`. |

---

## Database Configuration

Default connection settings (from `src/main/resources/application.properties`):

| Setting  | Value                                         |
| -------- | --------------------------------------------- |
| URL      | `jdbc:postgresql://localhost:5050/realestate` |
| Username | `spring`                                      |
| Password | `spring`                                      |

---

## Testing

All tests run with a single command against the `test` profile (see [Run the tests](#4-run-the-tests)):

```bash
docker-compose -f docker-compose.test.yml up -d
.\gradlew test
```

Test classes by category:

| Category                     | Class(es)                                                                                                                                                   |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Repository integration tests | `PropertyRepositoryIntegrationTest`, `AppUserRepositoryIntegrationTest`                                                                                     |
| Service integration tests    | `PropertyServiceIntegrationTest`                                                                                                                            |
| **API integration tests**    | `PropertyApiIntegrationTest`                                                                                                                                |
| **MVC integration tests**    | `PropertyMvcIntegrationTest`                                                                                                                                |
| **Role verification tests**  | `PropertyAuthorizationTest`                                                                                                                                 |
| **Mocking (unit) tests**     | `PropertyRestControllerUnitTest` (controller, `@MockitoBean`); `PropertyServiceTest`, `AgentServiceTest`, `BuyerServiceTest` (service, `@Mock`) |
| **`verify` tests**           | `PropertyRestControllerUnitTest`, `PropertyServiceTest`, `AgentServiceTest`                                                                         |

### Code coverage

Run the suite with coverage in IntelliJ (**Run → Run 'All Tests' with Coverage**) to see which packages
and classes are exercised:

![Code coverage](images/coverage.png)


### Continuous integration

`.gitlab-ci.yml` defines a pipeline that runs on every push, with two stages:

- **build** — `./gradlew --build-cache assemble`, pushes the Gradle build cache (`build`, `.gradle`).
- **test** — `./gradlew check` against a `postgres:18-alpine` service. The Spring `test` profile reaches
  it through `CI_DB_HOST_PORT=postgres:5432`; locally the same profile falls back to the Docker Compose DB
  on `localhost:5051`. A JUnit report is published as a pipeline artifact.

Test report of the latest successful pipeline: **[view report](https://gitlab.com/kdg-ti/programming-5/projects-25-26/acs201/roel.gjura/spring-backend/-/pipelines/2565690704/test_report)**


---

## Project Structure

```
src/
├── main/
│   ├── java/be/kdg/realestate/
│   │   ├── domain/                 # JPA entities, enums, join entities
│   │   │   └── exception/          # Custom exceptions
│   │   ├── service/                # Services (concrete classes, no interfaces)
│   │   ├── repository/             # Spring Data JPA repositories
│   │   ├── controller/             # MVC controllers (+ viewmodel, global error handler)
│   │   ├── webapi/                 # REST controllers (+ dto, MapStruct mappers)
│   │   ├── security/               # Spring Security config, login, user details
│   │   └── config/                 # Web MVC config + converters
│   └── resources/
│       ├── application.properties
│       ├── templates/              # Thymeleaf HTML templates
│       ├── sample-data/agents.csv  # Sample CSV for the bulk upload
│       └── sql/data.sql            # Seed data
└── test/
    └── java/be/kdg/realestate/     # JUnit 5 + Mockito; @SpringBootTest integration tests
```

---

## Week 3

### Creating a property - Created (201)

**Request:**

```
POST /api/properties HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "title": "Cozy Studio in Antwerp",
  "price": 185000.00,
  "sizeSqM": 42,
  "propertyType": "APARTMENT",
  "available": true,
  "imageUrl": null
}
```

**Response:**

```
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 14,
  "title": "Cozy Studio in Antwerp",
  "listingDate": "2026-03-06",
  "price": 185000.0,
  "sizeSqM": 42,
  "propertyType": "APARTMENT",
  "available": true,
  "imageUrl": null,
  "luxury": false
}
```

### Creating a property - Bad Request (400) — blank title

**Request:**

```
POST /api/properties HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "title": "",
  "price": 185000.00,
  "sizeSqM": 42,
  "propertyType": "APARTMENT",
  "available": true
}
```

**Response:**

```
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "status": 400,
  "message": "title: Title is required",
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2026-03-06T14:30:00"
}
```

### Creating a property - Bad Request (400) — negative price

**Request:**

```
POST /api/properties HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "title": "Invalid Property",
  "price": -50000,
  "sizeSqM": 42,
  "propertyType": "APARTMENT",
  "available": true
}
```

**Response:**

```
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "status": 400,
  "message": "price: Price must be greater than zero",
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2026-03-06T14:30:00"
}
```

### Creating a property - Bad Request (400) — missing property type

**Request:**

```
POST /api/properties HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "title": "No Type Property",
  "price": 200000,
  "sizeSqM": 60,
  "propertyType": null,
  "available": true
}
```

**Response:**

```
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "status": 400,
  "message": "propertyType: Property type is required",
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2026-03-06T14:30:00"
}
```

### Updating a property - OK (200) - update price and availability

**Request:**

```
PATCH /api/properties/1 HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "price": 525000.00,
  "available": false
}
```

**Response:**

```
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 1,
  "title": "Modern City Apartment",
  "listingDate": "2024-01-15",
  "price": 525000.0,
  "sizeSqM": 85,
  "propertyType": "APARTMENT",
  "available": false,
  "imageUrl": "https://images.unsplash.com/...",
  "luxury": false
}
```

### Updating a property - OK (200) — update title only

**Request:**

```
PATCH /api/properties/2 HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "title": "Renovated City Apartment"
}
```

**Response:**

```
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 2,
  "title": "Renovated City Apartment",
  "listingDate": "2023-11-20",
  "price": 320000.0,
  "sizeSqM": 120,
  "propertyType": "HOUSE",
  "available": true,
  "imageUrl": "https://images.unsplash.com/...",
  "luxury": false
}
```

### Updating a property - Bad Request (400) — empty title

**Request:**

```
PATCH /api/properties/1 HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "title": ""
}
```

**Response:**

```
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "status": 400,
  "message": "title: Title must be between 1 and 100 characters",
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2026-03-06T14:30:00"
}
```

### Updating a property - Bad Request (400) — negative price

**Request:**

```
PATCH /api/properties/1 HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "price": -100
}
```

**Response:**

```
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "status": 400,
  "message": "price: Price must be greater than zero",
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2026-03-06T14:30:00"
}
```

### Updating a property - Not Found (404)

**Request:**

```
PATCH /api/properties/99999 HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json

{
  "price": 300000
}
```

**Response:**

```
HTTP/1.1 404 Not Found
Content-Type: application/json

{
  "status": 404,
  "message": "Property with id 99999 not found",
  "errorCode": "RESOURCE_NOT_FOUND",
  "timestamp": "2026-03-06T14:30:00"
}
```

---

## Week 4 — Spring Security

### Pages

| Access                                                          | URL                                |
| --------------------------------------------------------------- | ---------------------------------- |
| [Public — Properties listing](http://localhost:8080/properties) | `http://localhost:8080/properties` |
| [Requires login — Buyers listing](http://localhost:8080/buyers) | `http://localhost:8080/buyers`     |

The **property detail page** (`/properties/{id}`) is also public but shows **more information when logged in**: authenticated users see the full Interested Buyers table, while anonymous users see only a count and a prompt to log in.

### Seed Users

| Username         | Password   | Role  |
| ---------------- | ---------- | ----- |
| `admin`          | `admin`    | ADMIN |
| `sarah.mitchell` | `password` | AGENT |
| `michael.chen`   | `password` | AGENT |
| `emma.rodriguez` | `password` | AGENT |
| `andu`           | `password` | AGENT |
| `roeli`          | `roeli`    | AGENT |
| `olivia.brown`   | `password` | AGENT |
| `john.williams`  | `password` | BUYER |
| `maria.garcia`   | `password` | BUYER |

All accounts are available on the login page at `/login`.

---

## Week 5 — Roles, Ownership & CSRF

Three roles — **ADMIN**, **AGENT**, **BUYER** — plus unauthenticated visitors. Users are persisted in `app_users`, and every property has an `owner` (the `AppUser` that created it). A property can be edited or deleted only by its owner or an admin, so two agents cannot modify each other's listings.

### Seed users

Full list with passwords and roles is in [Seed Users](#seed-users) below: 1 admin, 6 agents, 2 buyers. Each agent/buyer is linked to its domain row, and several properties are already owned when the app starts.

### Who can do what

| Action                               | Unauthenticated | BUYER | AGENT | ADMIN |
| ------------------------------------ | :-------------: | :---: | :---: | :---: |
| Browse properties / agents           |       ✅        |  ✅   |  ✅   |  ✅   |
| View interested-buyer data           |       ❌        |  ✅   |  ✅   |  ✅   |
| Create a property (becomes owner)    |       ❌        |  ❌   |  ✅   |  ✅   |
| Edit / delete **own** property       |       ❌        |  ❌   |  ✅   |  ✅   |
| Edit / delete **others'** properties |       ❌        |  ❌   |  ❌   |  ✅   |
| Add / delete agents and buyers       |       ❌        |  ❌   |  ❌   |  ✅   |

### Hidden from unauthenticated users

On the [property detail page](http://localhost:8080/properties/1) the _Interested Buyers_ table is shown only to logged-in users; anonymous visitors see just a count and a login prompt. Action buttons (Add / Edit / Delete) are hidden when not allowed, and the backend re-checks every mutation — hiding a button is never the only guard.

### Ownership & CSRF

Relation: `Property.owner → AppUser`. The owner-or-admin rule is enforced in `PropertyServiceImpl.checkOwnerOrAdmin` for both the web pages and the REST API (`PATCH` / `DELETE /api/properties/{id}` return `403` otherwise). State-changing requests require authentication, and CSRF is enabled with a cookie-based token (AJAX sends it back as the `X-XSRF-TOKEN` header).

---

## Week 11 — Embedded frontend (npm + webpack)

JavaScript and styling are bundled with **webpack** into `src/main/resources/static/` and loaded by the
Thymeleaf templates. Reusable helpers are ES modules under `src/main/js/lib/` (`csrf.js`, `dom.js`),
imported by the page entries (`site.js`, `properties.js`, `property-details.js`). Bootstrap is customized
with Sass in `src/main/scss/site.scss` (variables, nesting and a mixin), which also imports Bootstrap Icons.

### Bootstrap icon

- **Icon:** `bi-gem`, next to the "LuxeEstate" brand in the navbar.
- **URL:** http://localhost:8080/ (top-left brand, shown on every page).
- **Source:** `src/main/resources/templates/fragments.html` (navbar brand). Icons come from the
  `bootstrap-icons` npm package, imported in `src/main/scss/site.scss`.

### Client-side form validation

- **Form:** the AJAX "Add Property" form.
- **URL:** http://localhost:8080/properties → expand **Add Property** and submit with empty/invalid fields.
- **Source:** `src/main/js/properties.js` — validates with **joi** before the `fetch` POST.

### JavaScript dependencies

| Package                                          | What it does here                                    | Source file                       | What you do to see it                                              |
| ------------------------------------------------ | ---------------------------------------------------- | --------------------------------- | ----------------------------------------------------------------- |
| [joi](https://www.npmjs.com/package/joi)         | Validates the Add-Property form on the client        | `src/main/js/properties.js`       | Submit the Add-Property form with bad input → inline errors        |
| [dayjs](https://www.npmjs.com/package/dayjs)     | Formats the listing date on a newly added card       | `src/main/js/properties.js`       | Add a property → the new card shows "Listed \<date\>"             |
| [dompurify](https://www.npmjs.com/package/dompurify) | Sanitizes HTML before it is inserted via `innerHTML` | `src/main/js/property-details.js` | Open any property detail page → the agents list runs through it    |

(Plus `bootstrap` and `bootstrap-icons` for styling and icons.)

## Week 12 — Async upload & caching

### Asynchronous CSV upload (admin only)

An admin can bulk-create agents from a CSV file at **`/agents/upload`** (also in the navbar "Add New" dropdown).
The controller opens the file stream on the request thread and hands it to an `@Async` service method, then
returns immediately — the browser never waits for the import to finish.

- **Upload page:** `AgentUploadController` → `templates/agents/upload.html`. Admin-only via
  `@PreAuthorize("hasRole('ADMIN')")` on the controller.
- **Background work:** `AgentService.importAgents(InputStream)` is `@Async`, so it runs on a separate thread.
  `@EnableAsync` is on `RealEstateV2App`. A random `sleep` per row simulates slow processing.
- **Sample file:** `src/main/resources/sample-data/agents.csv` — one agent per line, semicolon-separated:
  `name;agentType;hireDate;yearsExperience;rating;active;photoUrl` (lines starting with `#` are ignored).
- **Why pass the stream, not the `MultipartFile`?** The upload's temp file is cleaned up once the request
  returns, so the stream is opened on the request thread before the background thread reads it.

### Search with caching

Agent search (`AgentService.searchAgentsByName`) is annotated `@Cacheable("agentSearch")`, so a repeated search
for the same term is served from the cache instead of querying the database again. The single-record writes
(`saveAgent`, `addAgent`, `deleteAgent`) carry `@CacheEvict(allEntries = true)` so the search never returns
stale data. The bulk `importAgents` runs on another thread and creates agents via self-invocation, where a
declarative `@CacheEvict` does not fire, so it clears the `agentSearch` cache explicitly through the
`CacheManager` once the import finishes. `@EnableCaching` is on `RealEstateV2App`; Spring Boot auto-configures
a simple in-memory cache manager.
