# Architecture and rubric evidence

## Web classification

This is a Java Web-Based Project. The browser client is a responsive HTML/CSS/JavaScript interface. Jakarta Servlets expose HTTP endpoints. JDBC DAOs persist users, recipes, reviews and moderation activity in H2. It is not a Swing/JavaFX desktop GUI, so the GUI rubric does not apply.

## Request flow

```text
Browser -> fetch() -> CSRF filter -> Servlet -> Service/DAO -> HikariCP -> JDBC -> H2
             ^           |                         |
             +----- JSON response <---------------+
```

Startup separates HikariCP configuration, schema creation, legacy credential
migration, and catalog seeding. The frontend's shared API client is in
`api-client.js`; page rendering and user interactions remain in `app.js`.

## ER sketch

```text
USERS (id PK, name, email, role) 1 ────< RECIPES (id PK, author_id FK, status)
USERS (id PK) 1 ────< REVIEWS (id PK, user_id FK, recipe_id FK, rating)
RECIPES (id PK) 1 ────< REVIEWS
```

## Rubric evidence checklist

- Problem and solution: user/admin role journeys, navigation hierarchy, empty/error/loading states and responsive breakpoint strategy.
- Core Java: records for immutable domain data, enum role modelling, generics in collection APIs, exception handling, try-with-resources, separation of model/DAO/servlet layers.
- JDBC: HikariCP-backed H2 connections, startup schema/migration/catalog bootstrap, schema constraints, prepared statements, transactional account deletion, aggregate rating query and moderation update.
- Servlets: GET/POST/PATCH endpoints, JSON serialization, HTTP status codes, session-bound CSRF validation and browser `fetch()` integration.
- Security: salted PBKDF2-HMAC-SHA256 password hashes, one-time transactional migration of legacy plaintext rows, no public demo credentials, session ID rotation, per-request admin-role checks, and configurable HttpOnly/SameSite/Secure session cookies.
- Verification: Maven tests use isolated in-memory H2; integration cases cover credential migration, rollback integrity, concurrent unique-account registration and servlet CSRF/authorization behavior.
