# Week 4 — Spring Security

## What we built

Spring Security was added to the RealEstateV2 application. Users can log in and out, certain pages are protected, and the property detail page shows extra information to authenticated users.

---

## Files added / changed

| File | What it does |
|---|---|
| `build.gradle` | Added `spring-boot-starter-security`, `spring-security-test`, `thymeleaf-extras-springsecurity6` |
| `SecurityConfig.java` | Defines which URLs are public, which require login, CSRF disabled, custom login/logout config |
| `UserDetailsServiceImpl.java` | Loads an `AppUser` from the database and hands it to Spring Security |
| `LogInController.java` | Serves the GET `/login` page (POST is handled by Spring Security itself) |
| `AppUser.java` | JPA entity in `business/domain/` that implements `UserDetails` |
| `Role.java` | Enum: `ADMIN`, `AGENT`, `BUYER` |
| `AppUserRepository.java` | Generic repository interface for `AppUser` |
| `AppUserJpaRepository.java` | Spring Data JPA interface |
| `AppUserRepositoryAdapter.java` | Adapter wiring the JPA interface to the generic interface |
| `data.sql` | Seeded 9 app users (1 ADMIN, 6 AGENT, 2 BUYER) with BCrypt-hashed passwords |
| `fragments.html` | Navbar now shows username + role badge + Logout button when logged in; Login button when not |
| `login.html` | Custom login page with a demo-credentials table |
| `property-details.html` | Interested Buyers table is only shown to authenticated users |

---

## How Spring Security works in this project

### 1. Dependency chain

```
HTTP request
    ↓
Spring Security Filter Chain  (SecurityConfig)
    ↓ — is the URL public?
    ↓ — is the user authenticated? if not → redirect /login
    ↓
Controller → Service → Repository
```

`SecurityConfig` is a `@Configuration` class with a `SecurityFilterChain` bean. This bean decides:
- Which URLs are **publicly accessible** (no login needed)
- Which URLs **require authentication**
- Where the login form is
- Where to go after logout
- Whether CSRF protection is active (disabled here per assignment)

### 2. Authentication flow

1. User submits the login form at `/login` (POST, handled automatically by Spring Security).
2. Spring Security calls `UserDetailsServiceImpl.loadUserByUsername(username)`.
3. That method fetches the `AppUser` entity from the database by username.
4. `AppUser` implements `UserDetails`, so it is returned directly.
5. Spring Security compares the submitted password against the stored BCrypt hash using `BCryptPasswordEncoder`.
6. If it matches, the user is logged in and a session cookie is set.
7. The `AppUser` object is stored in the `SecurityContext` for the duration of the session.

### 3. AppUser entity

```java
@Entity
@Table(name = "app_users")
public class AppUser implements UserDetails {
    private String username;
    private String password;   // BCrypt hash, 60 chars
    private Role role;         // ADMIN | AGENT | BUYER
    @OneToOne Agent agent;     // null for ADMIN/BUYER
    @OneToOne Buyer buyer;     // null for ADMIN/AGENT

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
```

By implementing `UserDetails`, `AppUser` plugs directly into Spring Security without any conversion step.

### 4. URL access rules (SecurityConfig)

```java
// Public: static assets
requestMatchers(GET, "/webjars/**", "/js/**").permitAll()

// Public: browsing
requestMatchers(GET, "/", "/login", "/properties", "/properties/{id}", "/agents", "/agents/{id}").permitAll()

// Public: read-only REST
requestMatchers(GET, "/api/**").permitAll()

// Everything else (buyers, agents/add, properties/add, POST/PATCH/DELETE api) requires login
anyRequest().authenticated()
```

### 5. CSRF disabled

CSRF (Cross-Site Request Forgery) protection is temporarily disabled:

```java
.csrf(AbstractHttpConfigurer::disable)
```

When CSRF is enabled, every state-changing HTTP request (POST/PATCH/DELETE) must include a secret token that was issued to the current session. This prevents malicious sites from making requests on behalf of a logged-in user. It was disabled here because the assignment asked for it (the AJAX calls and form submissions work without it in a dev environment). In production it should be re-enabled.

---

## What's public vs. what's protected

| URL | Access |
|---|---|
| `/` | Public |
| `/properties` | Public |
| `/properties/{id}` | Public (but shows more when logged in — see below) |
| `/agents` | Public |
| `/agents/{id}` | Public |
| `/login` | Public |
| `/buyers/**` | **Requires login** |
| `/agents/add` | **Requires login** |
| `/properties/add` | **Requires login** |
| `POST/PATCH/DELETE /api/**` | **Requires login** |

---

## Different information based on login status

On the **property detail page** (`/properties/{id}`), the Interested Buyers section behaves differently:

- **Anonymous user:** sees a lock icon with "Buyer information is restricted", plus a count of how many buyers are on record, and a "Log in to view" button.
- **Authenticated user:** sees the full buyers table (name, type, average spending).

This is implemented using Thymeleaf's `sec:authorize` attribute:

```html
<!-- Only authenticated users see the buyers table -->
<div sec:authorize="isAuthenticated()">
    <table class="table table-striped" th:if="${buyers != null and !#lists.isEmpty(buyers)}">
        ...
    </table>
</div>

<!-- Anonymous users see a teaser -->
<div sec:authorize="!isAuthenticated()">
    <div class="alert alert-info">
        <i class="bi bi-lock-fill"></i>
        Buyer information is restricted.
        <span th:text="' ' + ${#lists.size(buyers)} + ' interested buyer(s) on record.'"></span>
        <a th:href="@{/login}" class="btn btn-sm btn-primary">Log in to view</a>
    </div>
</div>
```

The navigation bar also adapts: authenticated users see the Buyers menu link, Add New dropdown, their username with role badge, and a Logout button. Anonymous users see only a Login button.

---

## Seed users

All passwords are stored as BCrypt hashes in the `app_users` table.

| Username | Password | Role |
|---|---|---|
| `admin` | `admin` | ADMIN |
| `sarah.mitchell` | `password` | AGENT |
| `michael.chen` | `password` | AGENT |
| `emma.rodriguez` | `password` | AGENT |
| `andu` | `password` | AGENT |
| `roeli` | `roeli` | AGENT |
| `olivia.brown` | `password` | AGENT |
| `john.williams` | `password` | BUYER |
| `maria.garcia` | `password` | BUYER |

---

## Examination Interview Questions

### Q1: What is the difference between server-side authorization and showing/hiding UI elements on the client side?

**Server-side authorization** is enforced by the back end. Spring Security intercepts HTTP requests *before* they reach any controller. If a user is not authenticated and requests `/buyers`, the server redirects them to `/login` — the response never contains buyer data. This cannot be bypassed: even if someone deletes the "hidden" element from the HTML in their browser devtools, the server still refuses the request.

**Client-side hiding** (using `sec:authorize` in Thymeleaf, or JS `if`-checks) is a *UX improvement only*. It makes the interface cleaner — anonymous users don't see links to pages they can't access. But it offers **zero security** on its own. A technically savvy user can navigate to the URL directly, and if only the link was hidden (not the route protected), the server would happily serve the page.

**Rule of thumb:**
- Server-side authorization → **security** (you must have it)
- Client-side hiding → **user experience** (you should have it, but it's not a substitute)

In this project, both are used together:
- **Server:** `/buyers/**` returns a 302 redirect to `/login` for anonymous users.
- **Client:** The "Buyers" nav link is hidden for anonymous users via `sec:authorize="isAuthenticated()"`.

### Q2: How are users stored in the database, and why?

Users are stored as a JPA entity called `AppUser` in the `app_users` table:

```sql
CREATE TABLE app_users (
    id       SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(60)  NOT NULL,   -- BCrypt hash
    role     VARCHAR(20)  NOT NULL,   -- ADMIN | AGENT | BUYER
    agent_id INTEGER REFERENCES agents(id),
    buyer_id INTEGER REFERENCES buyers(id)
);
```

Storing users in the database means:
- Users persist across restarts.
- You can add, update, or deactivate accounts without redeploying.
- Access control decisions can be made dynamically (e.g., check role before showing data).
- It follows the same architecture as all other entities in the project (repository pattern, JPA).

The `AppUser` entity implements `UserDetails`, which is the contract Spring Security uses to get the username, (hashed) password, and authorities of a user. Because `AppUser` already implements this interface, `UserDetailsServiceImpl.loadUserByUsername()` simply returns the fetched entity directly.

### Q3: What is the point of UserDetailsService?

`UserDetailsService` is the bridge between your user database and Spring Security. It has one method:

```java
UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;
```

Spring Security calls this method during login. It doesn't know or care where users are stored — relational database, LDAP, in-memory, file system. Your implementation decides. In this project:

```java
@Override
public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(username));
}
```

If the username is not found, throwing `UsernameNotFoundException` signals to Spring Security that authentication failed (it shows the "Invalid username or password" error on the login page).

### Q4: Why is password hashing essential?

Passwords are stored as **BCrypt hashes**, not plaintext. A hash is a one-way transformation:

```
"admin"  →  BCrypt  →  "$2a$12$99qEqV.MX55mbrUapGcBaOe7vRAGqhiAbV4bcTtbFbQko4ic/U9ku"
```

You **cannot reverse** this to get `"admin"` back. To verify a login attempt, Spring Security:
1. Takes the submitted plaintext password.
2. Runs it through BCrypt with the salt embedded in the stored hash.
3. Compares the result to the stored hash.

**Why this matters:**

1. **Database breach:** If an attacker steals the `app_users` table, they get hashes, not passwords. Cracking BCrypt is computationally expensive (cost factor 10–12 means millions of attempts per second on modern hardware are reduced to thousands).
2. **Password reuse:** Many users reuse passwords across sites. If your database stored plaintext and was breached, every site where they reused that password is now compromised. Hashes limit the damage.
3. **Developer trust:** Even the database administrator cannot read users' passwords.

BCrypt specifically includes a random **salt** (embedded in the hash string) so that two users with the same password produce different hashes, defeating pre-computed rainbow table attacks.

---

## Consistency of the implementation

The implementation is intentionally consistent:

- If you need to be logged in to **see** buyers, you also need to be logged in to **manage** agents and properties.
- You don't need to be logged in to **browse** listings (the public-facing catalogue).
- The REST API follows the same rules: `GET /api/**` is public, all mutations (POST/PATCH/DELETE) require a session.
- This makes sense for a real estate platform: anyone can browse available properties, but only registered users (agents/admins) can modify data.
