# Week 5 — Complex Authorization

## What we built

Week 5 adds **complex, record-level authorization** on top of the basic authentication from Week 4. The key idea: two users with the same role may still not be allowed to modify the same record. Every property now has an **owner** (the user who created it), and only that owner — or an ADMIN — can edit or delete it.

---

## Files added / changed

| File | What changed |
|---|---|
| `Property.java` | Added `owner` (`@ManyToOne AppUser`) — records who listed the property |
| `PropertyService.java` | Updated `savePropertyWithAssociations` to accept `AppUser owner`; new signatures for `deleteProperty` and `updateProperty` that accept the requesting user |
| `PropertyServiceImpl.java` | Sets owner on create; `checkOwnerOrAdmin()` helper throws `AccessDeniedException` for unauthorized attempts |
| `SecurityConfig.java` | Re-enabled CSRF with `CookieCsrfTokenRepository`; added role-based URL rules (AGENT/ADMIN for add, ADMIN for agent management) |
| `PropertyController.java` | Injects `@AuthenticationPrincipal AppUser currentUser`; sets owner on POST add; passes `canEdit` flag to detail template |
| `PropertyRestController.java` | REST mutations (POST/PATCH/DELETE) check ownership and return 403 Forbidden when not authorized |
| `PropertyJpaRepository.java` | Added `findByIdWithOwner` JOIN FETCH query; updated `findByIdWithBuyers` to also fetch owner |
| `PropertyRepository.java` | Declared `findByIdWithOwner` |
| `PropertyRepositoryAdapter.java` | Implemented `findByIdWithOwner` |
| `property-details.html` | Edit/Delete buttons wrapped with `th:if="${canEdit}"` — only visible to owner or ADMIN |
| `properties.html` | Add Property button and panel gated with `sec:authorize="hasAnyRole('AGENT','ADMIN')"` |
| `fragments.html` | "Add New" dropdown restricted to AGENT/ADMIN |
| `property-details.js` | Added `getCsrfToken()` helper; all PATCH/DELETE requests include `X-XSRF-TOKEN` header |
| `properties.js` | POST request includes `X-XSRF-TOKEN` header |
| `data.sql` | Added `UPDATE` statements to assign `owner_id` for all seeded properties |

---

## Roles and access rights

| Action | Unauthenticated | BUYER | AGENT | ADMIN |
|---|---|---|---|---|
| Browse properties/agents | ✅ | ✅ | ✅ | ✅ |
| View buyer data | ❌ | ✅ | ✅ | ✅ |
| Create a property | ❌ | ❌ | ✅ (becomes owner) | ✅ |
| Edit/delete own property | ❌ | ❌ | ✅ | ✅ |
| Edit/delete others' properties | ❌ | ❌ | ❌ | ✅ |
| Add/delete agents | ❌ | ❌ | ❌ | ✅ |

---

## How "complex authorization" works

### 1. Owner field on Property

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "owner_id")
private AppUser owner;
```

When an AGENT or ADMIN creates a property (either via the web form or the REST API), the currently-logged-in user is stored as the `owner`. This links an individual user to an individual record.

### 2. Checking ownership in the service

```java
private void checkOwnerOrAdmin(Property property, AppUser requestingUser, String action) {
    if (requestingUser.getRole() == Role.ADMIN) return; // ADMIN bypasses check
    AppUser owner = property.getOwner();
    if (owner == null || owner.getId() != requestingUser.getId()) {
        throw new AccessDeniedException("You can only " + action + " properties that you have listed.");
    }
}
```

This is called in `updateProperty` and `deleteProperty`. Two agents with the same `AGENT` role cannot modify each other's listings.

### 3. SecurityConfig role-based URL rules

```java
// Add property: AGENT or ADMIN only
requests.requestMatchers("/properties/add").hasAnyRole("AGENT", "ADMIN");

// Add agent: ADMIN only
requests.requestMatchers("/agents/add").hasRole("ADMIN");

// REST mutations require authentication (ownership checked per-endpoint)
requests.requestMatchers(HttpMethod.POST, "/api/**").authenticated();
requests.requestMatchers(HttpMethod.PATCH, "/api/**").authenticated();
requests.requestMatchers(HttpMethod.DELETE, "/api/**").authenticated();
```

### 4. Controller wires in the current user

```java
@PostMapping("/add")
public String addProperty(..., @AuthenticationPrincipal AppUser currentUser, ...) {
    propertyService.savePropertyWithAssociations(newProperty, agentIds, buyerIds,
            agentService, buyerService, currentUser);
    ...
}
```

### 5. `canEdit` flag sent to the template

```java
boolean canEdit = currentUser != null &&
    (currentUser.getRole() == Role.ADMIN
     || (property.getOwner() != null && property.getOwner().getId() == currentUser.getId()));
model.addAttribute("canEdit", canEdit);
```

In the template:
```html
<th:block th:if="${canEdit}">
    <button id="btn-edit-property" ...>Edit</button>
    <button id="btn-delete-property" ...>Delete Property</button>
</th:block>
```

---

## CSRF protection

### What is a CSRF attack?

A **Cross-Site Request Forgery** attack tricks a victim's browser into sending an authenticated request to your server from a malicious website. Because the browser automatically attaches session cookies to every request, the server cannot tell the difference between a request the user intentionally made and one crafted by an attacker.

**Example:** A user is logged into your real estate app. They visit a malicious site that contains:
```html
<img src="https://realestate.example.com/api/properties/5" style="display:none">
```
The browser fetches that URL, including the session cookie, and if the endpoint deletes property 5, the damage is done.

### Why is showing/hiding UI elements not enough?

Hiding the "Delete" button in HTML is a **UX improvement**, not security. The button can be un-hidden with browser devtools in seconds. The server must verify authorization on every request — independently of what the UI shows.

### The fix: CSRF tokens

Spring Security issues a secret token unique to the current session. Every state-changing request (POST/PATCH/DELETE) must include this token. A malicious site cannot read the token (same-origin policy), so it cannot forge valid requests.

**For Thymeleaf forms:** `th:action="@{/url}"` automatically injects `<input type="hidden" name="_csrf" value="...">`. No extra work needed.

**For AJAX requests:** We use `CookieCsrfTokenRepository.withHttpOnlyFalse()`. Spring Security stores the CSRF token in a cookie called `XSRF-TOKEN` that JavaScript can read (not HttpOnly). AJAX code reads the cookie and sends the token as the `X-XSRF-TOKEN` header:

```javascript
function getCsrfToken() {
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : '';
}

// In fetch call:
headers: {
    'Content-Type': 'application/json',
    'X-XSRF-TOKEN': getCsrfToken()
}
```

Spring Security validates the header against the stored token. A cross-origin attacker cannot read the cookie (same-origin policy), so they cannot include the correct header — the request is rejected with **403 Forbidden**.

---

## Server-side vs client-side authorization — why both matter

| | Client-side (Thymeleaf `sec:authorize`, JS checks) | Server-side (SecurityConfig, service checks) |
|---|---|---|
| **Purpose** | User experience — don't show links to forbidden actions | Security — reject unauthorized requests |
| **Bypassable?** | Yes — anyone can open DevTools and call the API directly | No — enforced before any business logic runs |
| **Required?** | No, but strongly recommended for UX | **Yes — mandatory** |

**Rule:** Client-side hiding + server-side enforcement = correct implementation. Either alone is incomplete.

---

## REST API authentication — best practices

The prompt asks: "At least one action of your web API should require authentication."

In this implementation, all state-changing REST endpoints (POST, PATCH, DELETE) require authentication:

```java
requests.requestMatchers(HttpMethod.POST, "/api/**").authenticated();
requests.requestMatchers(HttpMethod.PATCH, "/api/**").authenticated();
requests.requestMatchers(HttpMethod.DELETE, "/api/**").authenticated();
```

**Best practices for REST API authentication:**

1. **Return 401 Unauthorized** (not 302 redirect) when an unauthenticated client calls a protected endpoint. A redirect makes sense for browsers, not API clients.
2. **Return 403 Forbidden** when an authenticated client lacks permission (wrong role or not the owner).
3. **Keep GET endpoints public** when the data is not sensitive — REST APIs should be browsable.
4. **Use CSRF tokens for cookie-based sessions** — our JS clients include `X-XSRF-TOKEN` in every mutating request.
5. **Check ownership per record**, not just per role — two users of the same role should not share full access to all records.

---

## How cookies work in this context

1. After login, Spring Security creates a **session** and sets a `JSESSIONID` cookie in the response:
   ```
   Set-Cookie: JSESSIONID=abc123; Path=/; HttpOnly
   ```
2. The browser stores this cookie and sends it automatically with every subsequent request to the same domain:
   ```
   Cookie: JSESSIONID=abc123
   ```
3. Spring Security reads the session ID, looks up the session, retrieves the `SecurityContext`, and knows who the user is.
4. Additionally, Spring Security sets an `XSRF-TOKEN` cookie (not HttpOnly so JavaScript can read it):
   ```
   Set-Cookie: XSRF-TOKEN=d4f3...; Path=/
   ```
5. JavaScript reads `XSRF-TOKEN` and includes it as `X-XSRF-TOKEN` in AJAX requests. Spring Security validates both cookie and header match before allowing the request.

---

## Seed users (updated)

All passwords are BCrypt-hashed. Properties are pre-assigned to their owner as follows:

| Username | Password | Role | Owns properties |
|---|---|---|---|
| `admin` | `admin` | ADMIN | Family House with Garden, Country-side Farmhouse, City Center Retail Space, Seaside Studio Apartment |
| `sarah.mitchell` | `password` | AGENT | Modern Loft Downtown, Riverside Apartment |
| `michael.chen` | `password` | AGENT | Luxury Beachfront Villa |
| `emma.rodriguez` | `password` | AGENT | Cozy Suburban House |
| `andu` | `password` | AGENT | Downtown Office Space |
| `roeli` | `roeli` | AGENT | Industrial Warehouse Complex, Mountain View Chalet |
| `olivia.brown` | `password` | AGENT | Penthouse Suite Central, Presidential Penthouse Suite |
| `john.williams` | `password` | BUYER | (none — buyers cannot list properties) |
| `maria.garcia` | `password` | BUYER | (none — buyers cannot list properties) |

---

## Examination Interview Competencies

### Q1: What is "complex authorization" and how is it implemented here?

Simple authorization checks whether a user is **authenticated** and has the right **role**. Complex authorization goes further: it checks whether the user is authorized for a **specific record**.

In this project: two users both with the `AGENT` role cannot modify each other's property listings. The `Property` entity has an `owner` field. The service method `checkOwnerOrAdmin()` compares `property.getOwner().getId()` with `requestingUser.getId()`. If they differ and the user is not an ADMIN, an `AccessDeniedException` is thrown and the operation is rejected with 403 Forbidden.

### Q2: What is the difference between server-side authorization and client-side UI hiding?

**Server-side authorization** (in `SecurityConfig` and `PropertyServiceImpl`) intercepts the HTTP request before any controller code runs. It cannot be bypassed from the browser. Even if a user manually calls `DELETE /api/properties/5`, the server rejects it if they are not the owner.

**Client-side hiding** (Thymeleaf `sec:authorize`, `th:if="${canEdit}"`) removes buttons from the rendered HTML so users don't see actions they can't take. This is purely cosmetic — it can be circumvented by anyone with browser devtools.

**Both are needed:** security comes from the server, UX comes from the client.

### Q3: How does CSRF protection work? How does it differ for MVC vs the REST API?

**The attack:** A malicious site tricks your browser into sending a POST/DELETE to your server using your session cookie. The browser attaches cookies automatically, so the server cannot tell who really initiated the request.

**The fix:** A CSRF token — a secret only the server and the legitimate page share. Malicious sites cannot read it (same-origin policy).

**For MVC forms:** Thymeleaf's `th:action` automatically injects a `_csrf` hidden field. The server validates it on every POST.

**For the REST API (AJAX):** `CookieCsrfTokenRepository.withHttpOnlyFalse()` stores the token in the `XSRF-TOKEN` cookie. JavaScript reads the cookie and sends it as `X-XSRF-TOKEN` header. The server validates header against cookie. Cross-origin attackers cannot read the cookie, so they cannot forge the header.

**HTTP example — valid CSRF-protected PATCH:**
```
PATCH /api/properties/3 HTTP/1.1
Cookie: JSESSIONID=abc123; XSRF-TOKEN=tok456
X-XSRF-TOKEN: tok456
Content-Type: application/json

{"title": "Updated Title"}
```
Response: `200 OK`

**HTTP example — missing CSRF token:**
```
PATCH /api/properties/3 HTTP/1.1
Cookie: JSESSIONID=abc123
Content-Type: application/json

{"title": "Updated Title"}
```
Response: `403 Forbidden`

### Q4: How do cookies work and how are they transmitted?

1. Server sets a cookie in the response: `Set-Cookie: JSESSIONID=xyz; HttpOnly; Path=/`
2. Browser stores it and sends it automatically on every request to the same domain: `Cookie: JSESSIONID=xyz`
3. The server uses the session ID to look up the authenticated user in the `SecurityContext`

For CSRF, a second cookie `XSRF-TOKEN` is set without `HttpOnly` so JavaScript can read it and include it as a request header for API calls.

### Q5: What are best practices for REST API authorization?

1. **Return 401, not 302** for unauthenticated API calls — API clients cannot follow redirects.
2. **Return 403 Forbidden** when authenticated but not authorized (wrong role or not owner).
3. **Keep reads public** where data is not sensitive (public property listings).
4. **Require CSRF tokens** for session-based authentication + state-changing operations.
5. **Enforce ownership per record** — role alone is insufficient for complex authorization.
6. **Never trust the client** — always verify on the server, regardless of what the UI shows.
