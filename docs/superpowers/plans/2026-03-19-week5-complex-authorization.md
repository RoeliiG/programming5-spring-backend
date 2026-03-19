# Week 5 — Complex Authorization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add complex, record-level authorization — two roles (AGENT, ADMIN), ownership tracking on Property, CSRF protection, and consistent UI/API enforcement.

**Architecture:** Property gains an `owner` (AppUser) FK. Controllers inject the current user via `@AuthenticationPrincipal` and enforce that only the owner or ADMIN can modify/delete a property. CSRF is re-enabled with `CookieCsrfTokenRepository`; AJAX calls read the token from the `XSRF-TOKEN` cookie. SecurityConfig adds role-based URL restrictions on top of the existing authentication gate.

**Tech Stack:** Spring Security 6, Spring Boot 4, Thymeleaf + `thymeleaf-extras-springsecurity6`, Bootstrap 5, vanilla JS (fetch API)

---

## File Map

| File | Change |
|---|---|
| `business/domain/Property.java` | Add `owner` ManyToOne field |
| `security/SecurityConfig.java` | Enable CSRF + role-based URL rules |
| `business/service/PropertyService.java` | Add `isOwnerOrAdmin` helper; update `savePropertyWithAssociations` signature |
| `business/service/PropertyServiceImpl.java` | Set owner on save; ownership check in delete |
| `presentation/controller/PropertyController.java` | Inject current user; set owner on create; ownership gate on delete |
| `presentation/controller/PropertyRestController.java` | Ownership gate on PATCH/DELETE; set owner on POST |
| `repository/springDataJpa/PropertyJpaRepository.java` | Add `findByIdWithOwner` JOIN FETCH |
| `repository/PropertyRepository.java` | Declare `findByIdWithOwner` |
| `repository/springDataJpa/adapter/PropertyRepositoryAdapter.java` | Implement `findByIdWithOwner` |
| `templates/properties/property-details.html` | Show edit/delete only to owner or ADMIN |
| `templates/properties/properties.html` | Gate add-panel + delete button by role |
| `templates/fragments.html` | Gate Add New dropdown to AGENT/ADMIN |
| `static/js/property-details.js` | Add CSRF header to PATCH/DELETE |
| `static/js/properties.js` | Add CSRF header to POST |
| `resources/sql/data.sql` | Set owner_id for seeded properties |

---

### Task 1: Add `owner` field to Property

- [x] Modify `Property.java` to add `@ManyToOne(fetch=LAZY) AppUser owner` with `@JoinColumn(name="owner_id")`
- [x] Add getter `getOwner()` and setter `setOwner(AppUser owner)`

### Task 2: Repository — `findByIdWithOwner`

- [x] Add query to `PropertyJpaRepository` that JOIN FETCHes owner
- [x] Declare in `PropertyRepository` interface
- [x] Implement in `PropertyRepositoryAdapter`

### Task 3: SecurityConfig — CSRF + role rules

- [x] Enable `CookieCsrfTokenRepository.withHttpOnlyFalse()`
- [x] Add `hasAnyRole("AGENT","ADMIN")` for `/properties/add`
- [x] Add `hasRole("ADMIN")` for `/agents/add`, `/agents/{id}/delete`
- [x] Keep REST mutations as `.authenticated()` (ownership checked in controller)

### Task 4: Service — set owner on create, ownership check on delete

- [x] Update `savePropertyWithAssociations` to accept `AppUser owner` and call `property.setOwner(owner)`
- [x] Update `deleteProperty` to accept `AppUser requestingUser` and throw if not owner/admin

### Task 5: PropertyController — wire current user

- [x] Add `@AuthenticationPrincipal AppUser currentUser` to `addProperty` POST — set as owner
- [x] Add ownership check to `deleteProperty` POST

### Task 6: PropertyRestController — auth + ownership for mutations

- [x] Add `@AuthenticationPrincipal AppUser currentUser` to `createProperty` POST — set owner
- [x] Add ownership check to `updateProperty` PATCH
- [x] Add ownership check to `deleteProperty` DELETE

### Task 7: Pass `canEdit` flag to property-details template

- [x] In `PropertyController.showPropertyDetails`: compute `canEdit` = ADMIN or owner; add to model

### Task 8: Templates — hide actions by role/ownership

- [x] `property-details.html`: wrap Edit/Delete buttons with `th:if="${canEdit}"`
- [x] `properties.html`: wrap Add Property panel with `sec:authorize="hasAnyRole('AGENT','ADMIN')"`; wrap delete button
- [x] `fragments.html`: change Add New dropdown to AGENT/ADMIN only

### Task 9: JavaScript — CSRF token in AJAX

- [x] Add `getCsrfToken()` helper function in both JS files
- [x] Include `X-XSRF-TOKEN` header in POST/PATCH/DELETE fetch calls

### Task 10: data.sql — set owners for seeded properties

- [x] Use subqueries to assign property owners matching each property's primary agent's app user account

