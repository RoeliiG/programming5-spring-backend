# Week 2 — Explanation of Changes

This document explains every change made for the Week 2 assignment (REST API + JavaScript AJAX), acting as a teaching guide for students learning Spring REST and client-side JavaScript integration.

---

## 1. build.gradle — MapStruct Dependency

**File:** `build.gradle`

**What changed:** Three new dependencies were added:
```gradle
implementation 'org.mapstruct:mapstruct:1.6.3'
annotationProcessor 'org.mapstruct:mapstruct-processor:1.6.3'
annotationProcessor 'org.projectlombok:lombok-mapstruct-binding:0.2.0'
```

**Why it was needed:** MapStruct is a compile-time code generator that creates type-safe mapper implementations for converting between domain entities and DTOs. Instead of writing tedious manual mapping code (`dto.setName(entity.getName())`), you define an interface and MapStruct generates the implementation at compile time.

**What a student should understand:**
- `implementation` makes the MapStruct annotations available in your source code.
- `annotationProcessor` runs MapStruct's code generator during compilation — it reads your `@Mapper` interfaces and generates Java classes that implement them.
- The `lombok-mapstruct-binding` ensures Lombok's generated getters/setters are visible to MapStruct during annotation processing (both are annotation processors, and order matters).

---

## 2. DTOs — Data Transfer Objects

**Files:**
- `src/main/java/be/kdg/realestate/presentation/dto/PropertyDto.java`
- `src/main/java/be/kdg/realestate/presentation/dto/AgentDto.java`
- `src/main/java/be/kdg/realestate/presentation/dto/BuyerDto.java`
- `src/main/java/be/kdg/realestate/presentation/dto/ErrorDto.java`

**What they do:** DTOs are simple Java objects (POJOs) that define exactly what data the API sends back to the client. They are *not* JPA entities — they have no `@Entity`, no `@Id`, no relationship annotations.

**Why they were needed:**
- **Security:** Domain entities may contain sensitive fields or lazy-loaded collections that should not be exposed to API consumers.
- **Decoupling:** If the database schema changes (e.g., a column is renamed), the API contract (the DTO) can stay the same.
- **Control:** DTOs let you choose exactly which fields to include. For example, `PropertyDto` includes a `luxury` boolean (derived from `instanceof LuxuryProperty`) but does not include the raw `propertyAgents` join collection.
- **Serialization safety:** JPA entities with lazy-loaded collections will throw `LazyInitializationException` if serialized outside a transaction. DTOs avoid this entirely.

**What a student should understand:**
- A DTO is a "shape" — it defines what the JSON response looks like.
- `PropertyDto` has `propertyType` as a `String` (not an enum), because JSON consumers don't need Java enums.
- `ErrorDto` provides a structured error response with `status`, `message`, `errorCode`, and `timestamp`, so API clients can programmatically handle errors.

---

## 3. MapStruct Mappers

**Files:**
- `src/main/java/be/kdg/realestate/presentation/mapper/PropertyMapper.java`
- `src/main/java/be/kdg/realestate/presentation/mapper/AgentMapper.java`
- `src/main/java/be/kdg/realestate/presentation/mapper/BuyerMapper.java`

**What they do:** Each mapper is a Java interface annotated with `@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)`. MapStruct generates an implementation class at compile time. For example:

```java
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PropertyMapper {
    @Mapping(target = "propertyType", expression = "java(property.getPropertyType().name())")
    @Mapping(target = "luxury", expression = "java(property.isLuxury())")
    PropertyDto toDto(Property property);

    List<PropertyDto> toDtoList(List<Property> properties);
}
```

**Why they were needed:** Without MapStruct, you would write manual mapping code in every controller method. MapStruct eliminates boilerplate and reduces bugs from forgetting to map a field.

**How the pieces connect:**
1. `PropertyMapper` is a Spring bean (because of `componentModel = SPRING`).
2. The REST controller gets it injected via constructor injection.
3. When a request comes in, the controller calls the service to get a domain entity, then calls `propertyMapper.toDto(entity)` to convert it before returning.

**What a student should understand:**
- `@Mapping(target = "propertyType", expression = "java(...)")` is used when the mapping is not a simple field copy — here we call `.name()` on an enum to produce a String.
- `toDtoList()` works because MapStruct can automatically map lists if it knows how to map the element type.
- The generated implementation class (e.g., `PropertyMapperImpl`) is created in `build/generated/sources/annotationProcessor/` — you can look at it to see what MapStruct actually generates.

---

## 4. REST Controller — `PropertyRestController`

**File:** `src/main/java/be/kdg/realestate/presentation/controller/PropertyRestController.java`

**What it does:** Handles all HTTP requests under `/api/properties`. It has four endpoints:

| Method   | Path                           | What it does                                       |
|----------|--------------------------------|----------------------------------------------------|
| `GET`    | `/api/properties`              | Returns all properties as a JSON array             |
| `GET`    | `/api/properties/{id}`         | Returns one property as a JSON object              |
| `GET`    | `/api/properties/{id}/agents`  | Returns all agents linked to a specific property   |
| `DELETE` | `/api/properties/{id}`         | Deletes a property by ID                           |

**Why it was needed:** The existing `PropertyController` is an MVC controller (`@Controller`) that returns Thymeleaf view names. REST endpoints need a `@RestController` that returns data (JSON) directly via `ResponseEntity`.

**Key design decisions:**

### `@RestController` vs `@Controller`
`@RestController` = `@Controller` + `@ResponseBody`. Every method return value is automatically serialized to JSON (via Jackson) instead of being resolved as a view name.

### `ResponseEntity<>`
Every method returns `ResponseEntity<>`, which lets you control the HTTP status code explicitly:
- `ResponseEntity.ok(body)` → 200 with JSON body
- `ResponseEntity.noContent().build()` → 204 with no body
- Exceptions throw `ResourceNotFoundException` which is caught by the global exception handler → 404

### `@PathVariable`
`@PathVariable int id` extracts the `{id}` segment from the URL path. This is the correct way to identify a specific resource in REST — *not* `@RequestParam`.

### Nested endpoint (`/api/properties/{id}/agents`)
This follows REST convention: "give me all agents that belong to property #5" → `GET /api/properties/5/agents`. The controller first verifies the parent property exists (by calling `propertyService.getPropertyById(id)`, which throws 404 if not found), then fetches the agents.

**How it connects:**
1. HTTP request arrives at Spring's `DispatcherServlet`.
2. `DispatcherServlet` routes it to `PropertyRestController` based on the URL pattern.
3. The controller delegates to the service layer (no business logic in the controller).
4. The service returns domain entities.
5. The controller uses MapStruct mappers to convert entities to DTOs.
6. Spring's `HttpMessageConverter` (Jackson) serializes the DTOs to JSON.
7. The response is sent back with the appropriate HTTP status code.

---

## 5. Global Exception Handler Updates

**File:** `src/main/java/be/kdg/realestate/exception/GlobalExceptionHandler.java`

**What changed:** The exception handler was updated to differentiate between API requests (URL starts with `/api/`) and MVC requests.

For API requests, it returns `ResponseEntity<ErrorDto>` — a JSON error body with status code, message, error code, and timestamp.

For MVC requests, it continues to return `ModelAndView` pointing to Thymeleaf error templates.

**Why it was needed:** Without this, a `ResourceNotFoundException` thrown from the REST controller would return an HTML error page to an API client that expects JSON. API clients need structured JSON errors they can parse programmatically.

**What a student should understand:**
- `@ControllerAdvice` applies to *all* controllers in the application (both `@Controller` and `@RestController`).
- The `isApiRequest()` helper checks the URL prefix to decide the response format.
- `ResourceNotFoundException` is handled separately from `RealEstateException` because it needs a 404 status (not 400).
- The return type is `Object` to allow returning either `ResponseEntity<ErrorDto>` or `ModelAndView` from the same method.

---

## 6. JavaScript — `property-details.js`

**File:** `src/main/resources/static/js/property-details.js`

**What it does:**
1. On page load, calls `GET /api/properties/{id}/agents` to load the agents list via AJAX.
2. Provides a "Delete Property" button that calls `DELETE /api/properties/{id}` via AJAX.
3. Updates the DOM dynamically without page refresh.

**Key implementation details:**

### `fetch()` with `async`/`await`
```javascript
const resp = await fetch(`/api/properties/${propertyId}/agents`, {
    headers: { 'Accept': 'application/json' }
});
```
- `fetch()` is the modern browser API for HTTP requests (replaces `XMLHttpRequest`).
- `async`/`await` makes asynchronous code read like synchronous code.
- The `Accept: application/json` header tells the server we want JSON back.

### Explicit status code handling
```javascript
if (resp.status === 200) {
    const agents = await resp.json();
    renderAgents(container, agents);
} else if (resp.status === 204) {
    // No agents — show message
} else if (resp.status === 404) {
    const error = await resp.json();
    // Show error message
}
```
Each status code is handled explicitly — we do NOT just check `resp.ok` (which would treat 200 and 204 the same way).

### DOM updates without page refresh
When agents are loaded, the `renderAgents()` function builds HTML and sets it via `innerHTML`. When a property is deleted, the card content is replaced with a success message. No `window.location.reload()` is used.

### Security: HTML escaping
The `escapeHtml()` function prevents XSS attacks by using the browser's built-in text content escaping:
```javascript
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}
```

**Why it was needed:** The assignment requires client-side JavaScript that calls the REST API and updates the page dynamically. This demonstrates the full request-response cycle: browser → JavaScript fetch → Spring REST controller → Service → Repository → Database → back through the layers → JSON response → DOM update.

---

## 7. Template Update — `property-details.html`

**File:** `src/main/resources/templates/property-details.html`

**What changed:**
1. Added a hidden `<div id="property-data" data-property-id="...">` that passes the property ID from Thymeleaf to JavaScript via a `data-` attribute.
2. Replaced the server-rendered agents list with a `<div id="agents-container">` that shows a loading spinner until JavaScript populates it.
3. Added a "Delete Property" button (`<button id="btn-delete-property">`).
4. Added `<script src="/js/property-details.js" defer></script>` to load the JS file.

**Why it was needed:** The JavaScript needs to know the property ID to call the API, and it needs DOM elements to render into. The `data-` attribute is the standard way to pass server-side data to client-side JavaScript without inline scripts.

**What a student should understand:**
- `defer` on the `<script>` tag means the browser will download the script in parallel but only execute it after the HTML is fully parsed. This is equivalent to putting the script at the end of `<body>`, but cleaner.
- The agents section is now loaded via AJAX instead of Thymeleaf — this means the initial page load is faster (agents are loaded asynchronously) and demonstrates the REST API in action.
- The `id` attributes on HTML elements (`agents-container`, `btn-delete-property`, `property-card`) are hooks for JavaScript to find and manipulate those elements.

---

## 8. HTTP Test File — `api_tests.http`

**File:** `api_tests.http` (project root)

**What it does:** Contains HTTP request definitions for every REST endpoint, covering all possible status codes. These can be executed directly in IntelliJ IDEA's built-in HTTP client.

**Why it was needed:** It provides a quick way to manually test all API endpoints without a browser or Postman. Each request is separated by `###` and includes a descriptive comment.

**What a student should understand:**
- The `.http` format is supported natively by IntelliJ IDEA — click the green play button next to any request to execute it.
- Each endpoint is tested for both success and error cases (e.g., GET with a valid ID → 200, GET with an invalid ID → 404).
- The `Accept: application/json` header is included on GET requests to indicate we expect JSON.
- DELETE requests don't include an `Accept` header because a 204 response has no body.

---

## How Everything Connects — The Big Picture

```
Browser (property-details.html)
    │
    ├── Page loads → Thymeleaf renders HTML (server-side)
    │
    ├── JavaScript loads (property-details.js)
    │   │
    │   ├── fetch GET /api/properties/{id}/agents
    │   │   │
    │   │   └── PropertyRestController.getAgentsByPropertyId()
    │   │       ├── propertyService.getPropertyById(id)  ← verifies parent exists
    │   │       ├── agentService.getAgentsByPropertyId(id)  ← fetches agents
    │   │       └── agentMapper.toDtoList(agents)  ← converts to DTOs
    │   │           └── Returns ResponseEntity<List<AgentDto>> → JSON
    │   │
    │   └── fetch DELETE /api/properties/{id}
    │       │
    │       └── PropertyRestController.deleteProperty()
    │           ├── propertyService.deleteProperty(id)  ← business logic + DB delete
    │           └── Returns ResponseEntity 204 No Content
    │
    └── If error → GlobalExceptionHandler
        ├── API request? → ResponseEntity<ErrorDto> (JSON)
        └── MVC request? → ModelAndView (HTML error page)
```

The key architectural insight is **separation of concerns**:
- **Controllers** handle HTTP (request routing, status codes, response formatting)
- **Services** handle business logic (validation, rules, transactions)
- **Repositories** handle data access (SQL queries, JPA)
- **DTOs** define the API contract (what the client sees)
- **Mappers** bridge the gap between domain entities and DTOs
- **JavaScript** handles client-side interaction (AJAX calls, DOM updates)

Each layer only knows about the layer directly below it. The controller doesn't know about JPA. The service doesn't know about HTTP status codes. This makes the code modular, testable, and maintainable.
