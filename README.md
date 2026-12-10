# RecipeHub — Online Recipe Sharing Platform

RecipeHub is a Java Servlet and JDBC web application for discovering, sharing, rating, and discussing recipes. It is built as a Java Web-Based Project for the Online Recipe Sharing Platform topic.

## Team Insidious

| Role | Name | Roll number | Email |
|---|---|---|---|
| Leader | Kuldeep Tyagi | 25SCSE1010577 | kuldeep.25scse1010577@galgotiasuniversity.ac.in |
| Member | Vartika Singh | 25SCSE1011203 | vartika.25scse1011203@galgotiasuniversity.ac.in |
| Member | Harshit Sharma | 25SCSE1011220 | harshit.25scse1011220@galgotiasuniversity.ac.in |
| Member | Vedika | 25SCSE1010618 | vedika.25scse1010618@galgotiasuniversity.ac.in |

## Features

- **Recipe discovery:** Search recipes and filter by category, region/country, or dietary tag; switch between English and Hindi; use the surprise-me action.
- **Community contributions:** Register, sign in, update a profile, submit and manage recipes, save favourites in the browser, share approved recipes with direct links, rate recipes, and view or delete personal reviews.
- **Moderation:** Recipe submissions and edits enter a pending queue. Administrators can approve/reject or delete recipes, manage accounts and roles, control registration, view rating statistics and recent reviews, and inspect recent activity.
- **Curated catalog:** Regional Indian and international recipes use dish-specific Wikimedia Commons images and source credits. Catalog seeding is idempotent and supports Breakfast, Dinner, Dessert, and Vegetarian categories.
- **Responsive interface:** Mobile navigation, accessible controls, loading and error states, empty states, modal forms, and toast feedback.
- **Audit logging:** User and administrator activity is recorded asynchronously through a bounded `ExecutorService` with lifecycle shutdown.

### User workflows

1. Browse approved recipes, search by dish or ingredient, and filter by category, region, or dietary tag.
2. Open a recipe to view ingredients, instructions, preparation details, source-attributed imagery, and reviews.
3. Register or sign in to submit recipes, update your profile, manage your own submissions, and add or remove your reviews.
4. Save favourites in the current browser and share approved recipes with a direct link.
5. Administrators use the separate `/admin.html` portal to moderate submissions and manage community settings.

## Technology and architecture

- Frontend: HTML5, CSS3, and vanilla JavaScript using `fetch()` and JSON.
- Backend: Java 17+, Jakarta Servlet 6.0, and Apache Tomcat 10.1+.
- Persistence: JDBC, H2, and HikariCP connection pooling.
- JSON and tests: Jackson and JUnit 5.
- Structure: browser UI → CSRF filter and servlets → validation/service layer → JDBC DAOs → H2.

The project is a servlet-based application; it does not use Spring Boot, React, Hibernate, or MySQL. See [architecture and rubric evidence](docs/architecture.md).

### HTTP API

All API responses use JSON unless the response is empty. Mutating API requests are protected by the CSRF filter and require the session cookie and current `X-CSRF-Token` header.

| Method and path | Purpose | Access |
|---|---|---|
| `GET /api/auth` | Read current authentication state; issue/read the session CSRF token | Public/session |
| `POST /api/auth` | Register (`action: "register"`) or sign in; choose the `user` or `admin` portal | Public |
| `PATCH /api/auth` | Update the signed-in user's name, email, or password | User |
| `DELETE /api/auth` | Sign out and invalidate the current session | Session |
| `GET /api/recipes` | Search/filter approved recipes with `q`, `category`, `region`, and `diet`; `mine=true` lists the signed-in user's recipes | Public for catalog; user for `mine` |
| `POST /api/recipes` | Submit a recipe for moderation | User |
| `PUT /api/recipes/{id}` | Edit an owned recipe; edits return to pending moderation | Recipe owner |
| `DELETE /api/recipes/{id}` | Delete an owned recipe | Recipe owner |
| `GET /api/reviews/{recipeId}` | List reviews for a recipe; `?mine=true` lists the signed-in user's reviews | Public for recipe reviews; user for `mine` |
| `POST /api/reviews/{recipeId}` | Add a 1–5-star rating and comment to an approved recipe | User |
| `DELETE /api/reviews/{reviewId}` | Delete the signed-in user's review | Review owner |
| `GET /api/admin` | Load moderation queue, accounts, settings, statistics, reviews, and activity | Admin |
| `POST /api/admin/users` | Create an account with a role | Admin |
| `POST /api/admin/users/{id}/password` | Set a new password for an existing account | Admin |
| `PATCH /api/admin/users/{id}` | Update an account or role | Admin |
| `DELETE /api/admin/users/{id}` | Delete an account (an admin cannot delete their own active account) | Admin |
| `PATCH /api/admin/{recipeId}` | Approve or reject a recipe | Admin |
| `DELETE /api/admin/recipes/{id}` | Delete a recipe | Admin |
| `PATCH /api/admin/settings` | Enable or disable new registrations | Admin |

Protected admin endpoints re-check the account role against the database. To replace a forgotten user password, sign in at `/admin.html`, open **Manage accounts**, enter a new password for that account, and select **Set password**. Passwords are never displayed or retrievable; the administrator should share any temporary password privately. The administrator signs in at `/admin.html`; regular users sign in through the main site.

### Data model

| Table | Contents and constraints |
|---|---|
| `users` | Display name, unique email, password hash, role, optional bio, and creation time |
| `recipes` | Owner, title/description, category, preparation/cooking time, difficulty, ingredients, instructions, image and source URLs, region, dietary tags, moderation status, and creation time |
| `reviews` | Recipe/user relationship, 1–5 rating, comment, and creation time; one review per user per recipe |
| `activity_log` | Optional actor, action description, and timestamp |
| `app_settings` | Key/value settings, including whether new registrations are enabled |

Foreign keys preserve ownership and review relationships; deleting a recipe cascades to its reviews. Schema initialization includes compatible column upgrades. Startup initializes the schema, migrates any legacy plaintext credentials transactionally, and seeds the curated catalog. It creates the initial administrator only when a valid bootstrap password is configured.

## Security

- Passwords use salted PBKDF2-HMAC-SHA256 hashes; legacy plaintext credentials are migrated transactionally before authentication.
- State-changing API calls require a session-bound CSRF token. Protected administrator requests enforce role checks.
- Session cookies are HttpOnly and SameSite=Lax; the Secure attribute is configurable for HTTPS deployments.
- SQL statements are prepared, and user input is validated server-side.
- Configure the initial administrator password outside source control. Never commit credentials, session cookies, or database files.

## Build and test

Requirements: Java 17 or later, Maven 3.9+, and Apache Tomcat 10.1+. Maven compiles for Java 17.

```powershell
mvn clean verify
```

The tests use isolated in-memory H2 databases. The current verification evidence is **33 tests passed, 0 failures, 0 errors**. Coverage includes password migration, authorization, CSRF, input validation, approved-recipe reviews, transaction rollback, concurrent database operations, and authenticated admin dashboard/settings/password-reset behavior.

The test suites are `DatabaseIntegrationTest`, `PasswordHasherTest`, `RecipeServiceTest`, `AuthenticationServletTest`, `CsrfFilterTest`, and `ProtectedServletTest`. Maven test configuration disables administrator bootstrap and uses an in-memory database; test runs do not need the development database or an admin secret. GitHub Actions runs the same clean Maven verification for pushes and pull requests.

## Local deployment

Set an administrator password before the first start. It must contain at least 16 characters. To generate a random value for a temporary PowerShell session:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:RECIPEHUB_ADMIN_PASSWORD = [Convert]::ToBase64String($bytes)
```

Administrator bootstrap is one-time per database. The password must be available to Tomcat when the application starts, and is applied only while the `admin_password_initialized` setting is absent. Setting or changing the environment variable for an already-initialized database does not reset the password. There is no default or retrievable administrator password. For a local lockout, stop Tomcat and back up the database before following a controlled recovery procedure; do not alter bootstrap state on a shared or production database.

Set `CATALINA_HOME` to an Apache Tomcat 10.1 installation and run the supplied launcher after `mvn clean verify` has produced the WAR:

```powershell
$env:CATALINA_HOME = 'C:\path\to\apache-tomcat-10.1'
powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1
```

Open `http://localhost:8080/recipehub/`; the admin sign-in is at `http://localhost:8080/recipehub/admin.html`. The launcher checks Java, port availability, and application health before reporting success. It uses a project-local Tomcat base and stores the file-backed H2 database under `data\recipehub`. Local HTTP is intended for loopback development; set `RECIPEHUB_COOKIE_SECURE=true` when serving HTTPS through Tomcat or a trusted reverse proxy.

The generated WAR is `target/recipehub.war`. A successful build packages the application but does not itself start Tomcat. For HTTPS configuration, user sign-in autostart, and deployment smoke-test details, see [deployment verification](docs/deployment-verification.md).

### Configuration

| Environment variable / system property | Purpose | Default |
|---|---|---|
| `RECIPEHUB_ADMIN_PASSWORD` / `recipehub.admin.password` | One-time initial admin password (16–128 characters) | No admin is seeded |
| `RECIPEHUB_DB_USER` / `recipehub.db.user` | H2 database user | `sa` |
| `RECIPEHUB_DB_PASSWORD` / `recipehub.db.password` | H2 database password | Empty (local H2 default) |
| `recipehub.db` | H2 file or memory database path | `./data/recipehub` |
| `recipehub.db.poolSize` | Maximum pooled JDBC connections | `10` |
| `RECIPEHUB_COOKIE_SECURE` / `recipehub.cookie.secure` | Require HTTPS for session cookies | `true` (the local launcher uses `false` for HTTP unless overridden) |

Setting H2 credentials does not change the JDBC driver or database dialect. Protect the database and its backups with filesystem permissions.

### Deployment and maintenance scripts

| Script | Purpose |
|---|---|
| `scripts/start-recipehub.ps1` | Deploy the already-built WAR into the project-local Tomcat base and check homepage/API health |
| `scripts/configure-tomcat-https.ps1` | Configure Tomcat HTTPS using a certificate/keystore you supply |
| `scripts/install-recipehub-autostart.ps1` | Install or remove the per-user Windows startup shortcut and health watcher |
| `scripts/watch-recipehub.ps1` | Check application health and recover the local instance when configured |

Review each script's help and parameters before use. HTTPS scripts do not create certificates or choose a public hostname for you.

The submitted presentation is [available as a PDF](outputs/RecipeHub_Project_Presentation_Final.pdf). Its source generator is `scripts/create_presentation.py`; regenerating it requires Python 3, ReportLab, the included presentation assets, and the Windows fonts referenced by the script.

## Review 1 rubric evidence

- **Problem Understanding & Solution Design (8):** the README documents the problem, role journeys, responsive UI/UX, navigation and clear user/admin workflows.
- **Core Java Concepts (10):** layered model/DAO/service/servlet code uses exceptions, enums, records, collections/generics, prepared SQL and bounded multithreading for audit logging.
- **Database Integration (JDBC) (8):** HikariCP, prepared JDBC statements, H2 schema initialization, foreign keys, constraints, migration and aggregate queries cover database integration.
- **Servlets & Web Integration (7):** Jakarta Servlets provide JSON HTTP endpoints, browser `fetch()` integration, sessions, CSRF protection and role-authorized mutations.

## Review 2 and collaboration evidence

This Java web project aligns with the web-based rubric:

- **Code Quality & Testing (10):** layered servlets/services/DAOs, prepared JDBC, HikariCP, security controls, and the 33-test Maven verification described above.
- **Teamwork & Collaboration (5):** four contributors are visible on the [GitHub contributors dashboard](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/graphs/contributors). The merged work is attributable as follows:

  | Contributor | GitHub account | Contribution evidence |
  |---|---|---|
  | Kuldeep Tyagi (team leader) | [@tyagikuldeep151-cell](https://github.com/tyagikuldeep151-cell) | Core platform implementation, integration, testing, and submission documentation |
  | Vartika Singh | [@vartika2733-cyber](https://github.com/vartika2733-cyber) | Accessible recipe-discovery improvements in [PR #2](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/2) |
  | Harshit Sharma | [@Harshitxsh](https://github.com/Harshitxsh) | Recipe-review validation, regression tests, and submission verification in [PR #4](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/4) |
  | Vedika | [@vedikavedika896-svg](https://github.com/vedikavedika896-svg) | Shareable recipe deep links in [PR #3](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/3) |

- **Innovation / Extra Effort (2):** bilingual discovery, source-attributed recipe imagery, moderated publishing, asynchronous audit logging, and repeatable deployment scripts.

These are evidence for review, not a guarantee of a particular score. The [submission checklist](SUBMISSION_CHECKLIST.md) contains additional verification notes.

## Project resources

- [Application homepage](src/main/webapp/index.html)
- [Administrator portal](src/main/webapp/admin.html)
- [API client and frontend interactions](src/main/webapp/api-client.js)
- [Database schema](src/main/resources/schema.sql)
- [Regional and international recipe seed data](src/main/resources/regional-recipes.json)
- [International recipe seed data](src/main/resources/international-recipes.json)
- [Recipe image/source attribution data](src/main/resources/dish-images.json)
- [Architecture and ER overview](docs/architecture.md)
- [Deployment verification notes](docs/deployment-verification.md)
- [Presentation content outline](docs/presentation-content.md)
- [Final 8-slide presentation (PDF)](outputs/RecipeHub_Project_Presentation_Final.pdf)
- Public repository: https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project
