# Architecture and rubric evidence

## Web classification

This is a Java Web-Based Project. The browser client is a responsive HTML/CSS/JavaScript interface. Jakarta Servlets expose HTTP endpoints. JDBC DAOs persist users, recipes, reviews and moderation activity in H2. It is not a Swing/JavaFX desktop GUI, so the GUI rubric does not apply.

## Request flow

```text
Browser -> fetch() -> Servlet -> Service/DAO -> JDBC -> H2
             ^           |                         |
             +----- JSON response <---------------+
```

## ER sketch

```text
USERS (id PK, name, email, role) 1 ────< RECIPES (id PK, author_id FK, status)
USERS (id PK) 1 ────< REVIEWS (id PK, user_id FK, recipe_id FK, rating)
RECIPES (id PK) 1 ────< REVIEWS
```

## Rubric evidence checklist

- Problem and solution: user/admin role journeys, navigation hierarchy, empty/error/loading states and responsive breakpoint strategy.
- Core Java: records for immutable domain data, enum role modelling, generics in collection APIs, exception handling, try-with-resources, separation of model/DAO/servlet layers.
- JDBC: H2 connection bootstrap, schema constraints, seed data, prepared statements, aggregate rating query, moderation update.
- Servlets: GET/POST/PATCH endpoints, JSON serialization, HTTP status codes and browser `fetch()` integration.
