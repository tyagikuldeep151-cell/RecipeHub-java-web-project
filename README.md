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
- **Community contributions:** Register, submit and manage recipes, save favourites in the browser, share approved recipes with direct links, rate recipes, and manage personal reviews.
- **Moderation:** Administrators can review submissions, manage accounts and roles, control registration, view rating statistics, and inspect recent activity.
- **Curated catalog:** Regional Indian and international recipes use dish-specific Wikimedia Commons images and source credits. Catalog seeding is idempotent and supports Breakfast, Dinner, Dessert, and Vegetarian categories.
- **Responsive interface:** Mobile navigation, accessible controls, loading and error states, empty states, modal forms, and toast feedback.
- **Audit logging:** User and administrator activity is recorded asynchronously through a bounded `ExecutorService` with lifecycle shutdown.

## Technology and architecture

- Frontend: HTML5, CSS3, and vanilla JavaScript using `fetch()` and JSON.
- Backend: Java 17+, Jakarta Servlet 6.0, and Apache Tomcat 10.1+.
- Persistence: JDBC, H2, and HikariCP connection pooling.
- JSON and tests: Jackson and JUnit 5.
- Structure: browser UI → CSRF filter and servlets → validation/service layer → JDBC DAOs → H2.

The project is a servlet-based application; it does not use Spring Boot, React, Hibernate, or MySQL. See [architecture and rubric evidence](docs/architecture.md).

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

The tests use isolated in-memory H2 databases. The current verification evidence is **31 tests passed, 0 failures, 0 errors**. Coverage includes password migration, authorization, CSRF, input validation, approved-recipe reviews, transaction rollback, and concurrent database operations.

## Local deployment

Set an administrator password before the first start. It must contain at least 16 characters. To generate a random value for a temporary PowerShell session:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:RECIPEHUB_ADMIN_PASSWORD = [Convert]::ToBase64String($bytes)
```

Set `CATALINA_HOME` to an Apache Tomcat 10.1 installation and run the supplied launcher:

```powershell
$env:CATALINA_HOME = 'C:\path\to\apache-tomcat-10.1'
powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1
```

Open `http://localhost:8080/recipehub/`. The launcher uses a project-local Tomcat base and stores the file-backed H2 database under `data\recipehub`. Local HTTP is intended for loopback development; set `RECIPEHUB_COOKIE_SECURE=true` when serving HTTPS through Tomcat or a trusted reverse proxy.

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

## Review 2 and collaboration evidence

This Java web project aligns with the web-based rubric:

- **Code Quality & Testing (10):** layered servlets/services/DAOs, prepared JDBC, HikariCP, security controls, and the 31-test Maven verification described above.
- **Teamwork & Collaboration (5):** merged pull request [#2](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/2) records Vartika's accessible recipe-search improvements; [#3](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/3) records Vedika's shareable recipe links; [#4](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/4) records Harshit's review validation, regression tests, and submission verification.
- **Innovation / Extra Effort (2):** bilingual discovery, source-attributed recipe imagery, moderated publishing, asynchronous audit logging, and repeatable deployment scripts.

These are evidence for review, not a guarantee of a particular score. The [submission checklist](SUBMISSION_CHECKLIST.md) contains additional verification notes.

## Project resources

- [Architecture and ER overview](docs/architecture.md)
- [Deployment verification notes](docs/deployment-verification.md)
- [Presentation content outline](docs/presentation-content.md)
- [Final 8-slide presentation (PDF)](outputs/RecipeHub_Project_Presentation_Final.pdf)
- Public repository: https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project
