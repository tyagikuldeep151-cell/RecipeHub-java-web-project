# RecipeHub — Online Recipe Sharing Platform

RecipeHub is a Java Servlet + JDBC web application for discovering, sharing, rating and discussing recipes. It follows the official “Online Recipe Sharing Platform” topic and is deliberately classified as a **Java Web-Based Project** for evaluation.

## Team

| Role | Name | Roll number | Email |
|---|---|---|---|
| Leader | Kuldeep Tyagi | 25SCSE1010577 | kuldeep.25scse1010577@galgotiasuniversity.ac.in |
| Member | Vartika Singh | 25SCSE1011203 | vartika.25scse1011203@galgotiasuniversity.ac.in |
| Member | Harshit Sharma | 25SCSE1011220 | harshit.25scse1011220@galgotiasuniversity.ac.in |
| Member | Vedika | 25SCSE1010618 | vedika.25scse1010618@galgotiasuniversity.ac.in |

**Team name:** Insidious

## Rubric alignment

| Web rubric area | Evidence in this project |
|---|---|
| Problem Understanding & Solution Design (8) | role-based journeys, dashboard IA, ER diagram, REST-style servlet endpoints and documented requirements |
| Core Java Concepts (10) | records and encapsulated models, enum roles, generics, validation, custom exceptions, try-with-resources, clean separation of concerns and asynchronous activity logging with `ExecutorService`, `Runnable` and managed worker threads |
| Database Integration — JDBC (8) | `DatabaseConnection`, parameterized `RecipeDAO` queries, transactions, schema constraints and H2 seed data |
| Servlets & Web Integration (7) | `AuthServlet`, `RecipeServlet`, `AdminServlet`, JSON responses, session handling, responsive frontend and fetch-based API integration |

## Features from the topic sheet

- User: create an account, share/manage recipes, search/filter by category, region or country, dietary tag, rate and comment, and view recipe history.
- Admin: manage users, create/edit/delete accounts, change roles, approve/reject/delete recipes, update registration settings, view rating statistics and recent activity.
- Recipe catalog: a curated mix of regional Indian and international dishes, each with a dish-matching Wikimedia Commons photo and source credit. Seed data uses idempotent upgrades, supports all four categories (Breakfast, Dinner, Dessert and Vegetarian), and hides entries that do not have a verified image rather than showing dummy artwork.
- Language and discovery: switch the interface between English and Hindi from the top bar; use search, region/country, category and dietary filters, or the surprise-me dish button.
- Admin console: open `/admin.html` and sign in with the administrator account to review submissions, manage accounts and roles, control new account registration, and see live statistics, rating distribution and recent admin activity.
- Reviews: `GET /api/reviews/{recipeId}` lists reviews and `POST /api/reviews/{recipeId}` saves a 1–5 rating and comment for the logged-in session.
- Frontend controls: category counts and search filters use database recipes; region/country and dietary filters narrow the catalog; heart buttons save recipes in this browser; signing in enables submissions and reviews; “My recipes” lists pending and approved submissions; “My reviews” lists and lets users remove their own reviews.
- Separate sign-in portals: user accounts sign in from the main app; the administrator signs in only from `/admin.html`. The API enforces the selected portal and admin role on every protected admin request.
- UI: responsive dashboard, accessible controls, loading/error states, empty states, toast feedback and mobile navigation.
- Security and audit: new passwords use salted PBKDF2-HMAC-SHA256 hashes, legacy demo passwords are upgraded after successful login, and user/admin state changes are recorded in `activity_log`.
- Concurrency: user, recipe and review audit events are queued through a bounded `ExecutorService`; worker threads persist entries asynchronously so normal requests are not held up by audit I/O. The servlet lifecycle listener shuts the executor down cleanly during application stop.

## Run locally

1. Install Java 21 (LTS), Maven and Tomcat 10.1+. The project emits Java 17-compatible bytecode through Maven compiler release 17; use a Java 17 runtime only if the university specifically requires it.
2. Run `mvn clean package`.
3. Set `CATALINA_HOME`, then run `powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1` (or deploy `target/recipehub.war` manually and set `CATALINA_OPTS=-Drecipehub.db=<project>\data\recipehub` before starting Tomcat).
4. Open `http://localhost:8080/recipehub/`.

After setting `CATALINA_HOME`, the deployment and startup can also be repeated with `powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1`. The launcher uses a project-local Tomcat runtime base and stores the H2 database in `data\recipehub`, avoiding dependence on Tomcat's current working directory.

The default H2 database is file-backed at `./data/recipehub`; the launcher explicitly points it to the project `data\recipehub` path. Schema migrations and any missing catalog seed records are applied automatically at startup. Demo accounts: `demo@recipehub.dev` / `password` and `admin@recipehub.dev` / `password`.

### Troubleshooting a refused localhost connection

If the browser shows `ERR_CONNECTION_REFUSED` for `localhost:8080`, Tomcat is not running or is using another port. Confirm that `target/recipehub.war` has been copied into Tomcat's `webapps` directory, start Tomcat with `bin\startup.bat`, wait for deployment to finish, and then reload `/recipehub/`. A successful Maven build alone does not start the web server. If Tomcat reports a read-only H2 database, start it with `-Drecipehub.db=<project>\data\recipehub` or use the supplied launcher.

`mvn test` runs the automated unit tests; these tests also run as part of `mvn clean package`.

Public GitHub repository: **TO BE ADDED after the repository is created and made accessible.** Once available, place the exact URL here and in the presentation before submission. This environment cannot create a repository without GitHub account access.

## Project structure

```text
src/main/java/com/recipehub/
  model/       User, Recipe, Review, Role
  dao/         RecipeDAO and JDBC persistence
  service/     RecipeService and validation rules
  servlet/     AuthServlet, RecipeServlet, AdminServlet
src/main/resources/schema.sql
src/main/webapp/index.html, app.js, styles.css
docs/          architecture, ER diagram and marking evidence
```

## Safety and quality notes

All SQL uses prepared statements; new passwords use salted PBKDF2-HMAC-SHA256 hashes, and the demo account's legacy password is upgraded after a successful sign-in. State-changing actions are session-protected; user input is validated server-side; and the frontend escapes user content before rendering.
