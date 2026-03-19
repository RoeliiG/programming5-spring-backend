# Week 3 — Explanation

## What was implemented

### POST `/api/properties` — Create a new property
- Accepts a JSON body with `title`, `price`, `sizeSqM`, `propertyType`, `available`, and `imageUrl`.
- The `listingDate` is automatically set to today's date via MapStruct (`@Mapping(expression = "java(LocalDate.now())")`).
- Returns `201 Created` with the created property as JSON.
- Returns `400 Bad Request` when validation fails (e.g., blank title, negative price, missing type).

### PATCH `/api/properties/{id}` — Partially update a property
- Accepts a JSON body with any subset of fields: `title`, `price`, `sizeSqM`, `available`, `imageUrl`.
- Only non-null fields in the request body are applied to the existing entity (merge-patch semantics).
- Returns `200 OK` with the updated property.
- Returns `400 Bad Request` on validation errors, `404 Not Found` if the property doesn't exist.

### Validation
Jakarta Bean Validation (`@Valid`) is used on the request DTOs:
- `CreatePropertyDto`: `@NotBlank` on title, `@Positive` on price and sizeSqM, `@NotNull` on propertyType.
- `UpdatePropertyDto`: `@Size(min=1, max=100)` on title, `@Positive` on price and sizeSqM (using wrapper types `Double`/`Integer` so null means "don't update").

When validation fails, Spring throws `MethodArgumentNotValidException`, which is caught by `GlobalExceptionHandler` and returned as a `400` response with an `ErrorDto` body listing the failing fields and messages.

### MapStruct
- `PropertyMapper.toEntity(CreatePropertyDto)` is a new MapStruct mapping that converts the POST request DTO into a `Property` entity. It uses a custom expression for `listingDate` and ignores `id` (auto-generated) and association fields.
- `PropertyMapper.toDto(Property)` (existing) is used for responses — it uses custom expressions for `propertyType` (enum → string) and `luxury` (instanceof check).
- The PATCH update uses manual field-by-field merging in the service layer, which is the appropriate pattern for partial updates where only non-null fields should be applied.

### JavaScript AJAX integration
1. **Properties list page** (`properties.html` + `properties.js`):
   - A collapsible "Add Property" form is shown at the top of the page.
   - On submit, the form data is POSTed to `/api/properties` via `fetch()`.
   - On success (201), the new property card is prepended to the grid and the count is updated — all without page refresh.
   - On failure (400), the validation error message is displayed as an alert.

2. **Property details page** (`property-details.html` + `property-details.js`):
   - An "Edit" button toggles inline editing for title, price, size, and availability.
   - On "Save", only changed fields are sent as a PATCH request to `/api/properties/{id}`.
   - On success (200), the display values are updated in the DOM without page refresh.
   - "Cancel" restores the original values.

---

## Examination Interview Competencies

### Model binding for API endpoints
Model binding in Spring works through `@RequestBody` combined with Jackson JSON deserialization. When a POST or PATCH request arrives with `Content-Type: application/json`, Spring uses Jackson to deserialize the JSON body into the corresponding Java record (`CreatePropertyDto` or `UpdatePropertyDto`). Path variables are bound via `@PathVariable`. To add new model data, you add a field to the DTO record and Spring will automatically bind it from the JSON. On the client side, you add the corresponding field to the JavaScript `fetch()` request body.

### Where DTOs should be used and why
DTOs (Data Transfer Objects) are used in the presentation/API layer to:
- **Decouple** the API contract from the domain model — the domain entity may have fields or relationships that should not be exposed.
- **Control serialization** — we choose exactly which fields appear in the JSON response (e.g., `luxury` is a derived boolean, `propertyType` is serialized as a string).
- **Separate validation** — request DTOs carry validation annotations specific to the API contract, while the domain entity has its own business rules.
- **Different shapes for different operations** — `CreatePropertyDto` requires all mandatory fields, `UpdatePropertyDto` uses wrapper types to allow partial updates, and `PropertyDto` is the response shape.

### Server-side validation
Server-side validation uses Jakarta Bean Validation annotations (`@NotBlank`, `@Positive`, `@NotNull`, `@Size`) on the request DTO fields. The `@Valid` annotation on the controller method parameter triggers validation before the method body executes. If validation fails, Spring throws `MethodArgumentNotValidException`, which our `GlobalExceptionHandler` catches and converts into a `400 Bad Request` response with field-level error messages. To trigger a validation failure, send a request with an empty title or a negative price. To resolve it, provide valid values. Validation currently occurs on the server side — the HTML form attributes (`required`, `min`) provide client-side hints but are not a substitute for server-side enforcement.

### REST principles
- **URL patterns**: Resource-oriented paths (`/api/properties`, `/api/properties/{id}`), path variables for identifiers, no verbs in URLs.
- **HTTP verbs**: GET for retrieval, POST for creation, PATCH for partial update, DELETE for removal.
- **Status codes**: 200 OK, 201 Created, 204 No Content, 400 Bad Request, 404 Not Found.
- **Content negotiation**: `Content-Type: application/json` for request bodies, `Accept: application/json` for requesting JSON responses.
- **Statelessness**: Each request contains all information needed to process it.

### Browser developer tools
- **Elements tab**: Inspect and modify HTML/DOM in real-time.
- **Console tab**: View JavaScript errors and `console.log` output.
- **Network tab**: Inspect HTTP requests/responses — see request method, URL, headers, request body, response status, and response body. Useful for debugging AJAX calls.
- **Sources tab**: Set breakpoints in JavaScript, step through code.

### JavaScript Fetch API and async/await
The Fetch API (`fetch()`) is used to make HTTP requests from JavaScript. It returns a `Promise` that resolves to a `Response` object. Using `async/await` makes asynchronous code read like synchronous code:

```javascript
async function createProperty(data) {
    const resp = await fetch('/api/properties', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        },
        body: JSON.stringify(data)
    });
    if (resp.status === 201) {
        const property = await resp.json();
        // update DOM
    }
}
```

`async` marks a function as asynchronous (it returns a Promise). `await` pauses execution until the Promise resolves, without blocking the main thread. Error handling uses `try/catch` around `await` calls.
