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

## Review 2 rubric evidence

| Web rubric area | Evidence in this project |
|---|---|
| Code Quality & Testing (10) | Java 17-targeted WAR; servlet/service/DAO separation; HikariCP; 31 automated unit and H2 integration tests covering password migration, CSRF, servlet authorization, input validation, transaction integrity, and concurrent registration/reviews. |
| Teamwork & Collaboration (5) | Four team members are listed above. Record each person's actual work through their own GitHub commits or reviewed pull requests; do not claim individual contributions that are not verifiable in the repository. |
| Innovation / Extra Effort (2) | English/Hindi interface, curated recipe images with source credit, role-separated moderation, asynchronous bounded activity logging, and reproducible Tomcat deployment scripts. |

For review evidence, invite each teammate as a repository collaborator, assign a bounded task, and have them submit a pull request from their own GitHub account. Review and merge those contributions, then show the pull requests and Contributors page. GitHub credits commits to an account when their author email is verified; collaborator access alone does not prove a contribution.

## Features from the topic sheet

- User: create an account, share/manage recipes, search/filter by category, region or country, dietary tag, rate and comment, and view recipe history.
- Admin: manage users, create/edit/delete accounts, change roles, approve/reject/delete recipes, update registration settings, view rating statistics and recent activity.
- Recipe catalog: a curated mix of regional Indian and international dishes, each with a dish-matching Wikimedia Commons photo and source credit. Seed data uses idempotent upgrades, supports all four categories (Breakfast, Dinner, Dessert and Vegetarian), and hides entries that do not have a verified image rather than showing dummy artwork.
- Language and discovery: switch the interface between English and Hindi from the top bar; use search, region/country, category and dietary filters, or the surprise-me dish button.
- Admin console: provision an administrator password with `RECIPEHUB_ADMIN_PASSWORD` on first deployment, then open `/admin.html` to review submissions, manage accounts and roles, control new account registration, and see live statistics, rating distribution and recent admin activity.
- Reviews: `GET /api/reviews/{recipeId}` lists reviews and `POST /api/reviews/{recipeId}` saves a 1–5 rating and comment for the logged-in session.
- Frontend controls: category counts and search filters use database recipes; region/country and dietary filters narrow the catalog; heart buttons save recipes in this browser; approved recipes can be shared with a copyable deep link; signing in enables submissions and reviews; “My recipes” lists pending and approved submissions; “My reviews” lists and lets users remove their own reviews.
- Separate sign-in portals: user accounts sign in from the main app; the administrator signs in only from `/admin.html`. The API enforces the selected portal and admin role on every protected admin request.
- UI: responsive dashboard, accessible controls, loading/error states, empty states, toast feedback and mobile navigation.
- Security and audit: new passwords use salted PBKDF2-HMAC-SHA256 hashes; old plaintext rows are atomically migrated before authentication is available; state-changing API requests require a session-bound CSRF token; and user/admin state changes are recorded in `activity_log`.
- Concurrency: user, recipe and review audit events are queued through a bounded `ExecutorService`; worker threads persist entries asynchronously so normal requests are not held up by audit I/O. The servlet lifecycle listener shuts the executor down cleanly during application stop.

## Build, test and deploy

Requirements: Java 17 or later, Maven 3.9+, and Apache Tomcat 10.1+. Maven targets Java 17 bytecode.

1. Configure an administrator password before the first start. It must contain at least 16 characters. Keep it in a secret manager or process environment; do not commit it, store it in a checked-in properties file, or expose it in logs. For a temporary PowerShell session, generate a random value:

   ```powershell
   $bytes = New-Object byte[] 32
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
   $env:RECIPEHUB_ADMIN_PASSWORD = [Convert]::ToBase64String($bytes)
   ```

2. Run `mvn clean verify`.
3. Set `CATALINA_HOME`, then run `powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1`. The launcher uses a project-local Tomcat base and the file-backed `data\recipehub` H2 database.
4. Open `http://localhost:8080/recipehub/`. The local launcher defaults the session cookie's `Secure` attribute off for plain HTTP. For a TLS-terminated deployment, set `RECIPEHUB_COOKIE_SECURE=true` and configure HTTPS at Tomcat or a trusted reverse proxy.

On first startup, the application seeds its catalog owner with a random password and creates the administrator account only when `RECIPEHUB_ADMIN_PASSWORD` is configured. This setting is applied once; subsequent administrative password changes are not overwritten. Existing plaintext password values are migrated to PBKDF2 hashes in a transaction before catalog seeding or requests are served. Previously seeded public demo credentials are rotated, and the old demo catalog identity is renamed. Subsequent startups do not reapply the credential migration.

Configuration:

| Environment variable / system property | Purpose | Default |
|---|---|---|
| `RECIPEHUB_ADMIN_PASSWORD` / `recipehub.admin.password` | One-time initial admin password (16–128 chars) | No admin is seeded |
| `RECIPEHUB_DB_USER` / `recipehub.db.user` | H2 database user | `sa` |
| `RECIPEHUB_DB_PASSWORD` / `recipehub.db.password` | H2 database password | Empty (local H2 default) |
| `recipehub.db` | H2 file or memory database path | `./data/recipehub` |
| `recipehub.db.poolSize` | Maximum pooled JDBC connections | `10` |
| `RECIPEHUB_COOKIE_SECURE` / `recipehub.cookie.secure` | Require HTTPS for session cookies | `true` (launcher sets `false` for local HTTP unless overridden) |

Protect the H2 database and its backups with filesystem permissions. This project is configured for embedded H2; setting a database username/password does not switch the JDBC driver or schema dialect.

### Troubleshooting a refused localhost connection

If the browser shows `ERR_CONNECTION_REFUSED` for `localhost:8080`, Tomcat is not running or is using another port. Confirm that `target/recipehub.war` has been copied into Tomcat's `webapps` directory, start Tomcat with `bin\startup.bat`, wait for deployment to finish, and then reload `/recipehub/`. A successful Maven build alone does not start the web server. If Tomcat reports a read-only H2 database, start it with `-Drecipehub.db=<project>\data\recipehub` or use the supplied launcher.

`mvn test` runs unit and isolated H2 integration tests. `mvn clean verify` rebuilds the WAR and runs the full test lifecycle.

Public GitHub repository: https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project

## Project structure

```text
src/main/java/com/recipehub/
  model/       User, Recipe, Review, Role
  dao/         DAOs, HikariCP configuration, schema initialization and credential migration
  service/     RecipeService and validation rules
  servlet/     CSRF filter, auth/admin/recipe servlets and lifecycle listener
src/main/resources/schema.sql
src/main/webapp/index.html, api-client.js, app.js, styles.css
docs/          architecture, ER diagram and marking evidence
```

## Safety and quality notes

All SQL uses prepared statements; passwords are stored as salted PBKDF2-HMAC-SHA256 hashes and plaintext-password authentication is not supported. API state changes require a synchronizer CSRF token. Session cookies are HttpOnly and SameSite=Lax, and Secure is configurable for HTTPS deployments. User input is validated server-side; the frontend escapes user content before rendering.
