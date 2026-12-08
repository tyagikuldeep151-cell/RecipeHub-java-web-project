# RecipeHub — Online Recipe Sharing Platform

RecipeHub is a Java Servlet + JDBC web application for discovering, sharing, rating and discussing recipes. It follows the official “Online Recipe Sharing Platform” topic and is classified as a **Java Web-Based Project** for evaluation.

## Team

| Role | Name | Roll number | Email |
|---|---|---|---|
| Leader | Kuldeep Tyagi | 25SCSE1010577 | kuldeep.25scse1010577@galgotiasuniversity.ac.in |
| Member | Vartika Singh | 25SCSE1011203 | vartika.25scse1011203@galgotiasuniversity.ac.in |
| Member | Harshit Sharma | 25SCSE1011220 | harshit.25scse1011220@galgotiasuniversity.ac.in |
| Member | Vedika | 25SCSE1010618 | vedika.25scse1010618@galgotiasuniversity.ac.in |

**Team name:** Insidious

## Review 2 evidence

| Rubric area | Verifiable project evidence |
|---|---|
| Code Quality & Testing (10) | Java 17-targeted WAR, separated servlet/service/DAO layers, HikariCP, and automated unit and H2 integration tests. GitHub Actions runs `mvn clean verify` on pushes and pull requests. |
| Teamwork & Collaboration (5) | Merged contributions: Vartika improved accessible recipe search in [PR #2](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/2); Vedika added shareable recipe links in [PR #3](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/3); Harshit hardened review validation and finalized submission evidence in [PR #4](https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project/pull/4). |
| Innovation / Extra Effort (2) | English/Hindi interface, recipe deep links, source-attributed recipe images, role-separated moderation, asynchronous bounded activity logging, and reproducible Tomcat deployment scripts. |

The merged pull requests provide attribution evidence; they do not guarantee a particular rubric score. See the [submission checklist](SUBMISSION_CHECKLIST.md) for the current verification state.

## Features

- Discover recipes by search, category, region/country, or dietary tag; use the English/Hindi interface and surprise-me action.
- Share approved recipes using direct links, rate and comment, save favourites in the browser, and view or manage personal recipe and review history.
- Submit recipes for moderation. Administrators can manage accounts and roles, control registration, review submissions, inspect rating statistics, and view recent activity.
- Curated regional and international recipes use dish-specific Wikimedia Commons images and source credits. Catalog seeding is idempotent and supports Breakfast, Dinner, Dessert, and Vegetarian categories.
- Responsive interface with accessible controls, loading/error and empty states, toast feedback, and mobile navigation.
- Security and audit: salted PBKDF2-HMAC-SHA256 password hashes, transactional migration of legacy plaintext credentials, session-bound CSRF protection, role checks, and recorded user/admin activity.
- Asynchronous audit logging uses a bounded `ExecutorService` with clean servlet lifecycle shutdown.

## Build, test, and deploy

Requirements: Java 17 or later, Maven 3.9+, and Apache Tomcat 10.1+. Maven targets Java 17 bytecode.

Run the unit and isolated H2 integration tests and package the WAR:

```powershell
mvn clean verify
```

Configure an administrator password before the first start. It must contain at least 16 characters; keep it in a secret manager or process environment, never in source control or logs. For a temporary PowerShell session, generate a random value:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:RECIPEHUB_ADMIN_PASSWORD = [Convert]::ToBase64String($bytes)
```

Set `CATALINA_HOME`, then start the application:

```powershell
$env:CATALINA_HOME = 'C:\path\to\apache-tomcat-10.1'
powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1
```

Open `http://localhost:8080/recipehub/`. The local launcher defaults the session cookie's `Secure` attribute off for plain HTTP. For a TLS-terminated deployment, set `RECIPEHUB_COOKIE_SECURE=true` and configure HTTPS at Tomcat or a trusted reverse proxy.

On first startup, the application seeds its catalog owner with a random password and creates the administrator account only when `RECIPEHUB_ADMIN_PASSWORD` is configured. This setting is applied once; subsequent administrative password changes are not overwritten. Protect the file-backed H2 database and its backups with filesystem permissions.

### Configuration

| Environment variable / system property | Purpose | Default |
|---|---|---|
| `RECIPEHUB_ADMIN_PASSWORD` / `recipehub.admin.password` | One-time initial admin password (16–128 chars) | No admin is seeded |
| `RECIPEHUB_DB_USER` / `recipehub.db.user` | H2 database user | `sa` |
| `RECIPEHUB_DB_PASSWORD` / `recipehub.db.password` | H2 database password | Empty (local H2 default) |
| `recipehub.db` | H2 file or memory database path | `./data/recipehub` |
| `recipehub.db.poolSize` | Maximum pooled JDBC connections | `10` |
| `RECIPEHUB_COOKIE_SECURE` / `recipehub.cookie.secure` | Require HTTPS for session cookies | `true` (launcher sets `false` for local HTTP unless overridden) |

This project uses embedded H2; setting a database username or password does not switch the JDBC driver or schema dialect.

### Troubleshooting a refused localhost connection

If the browser shows `ERR_CONNECTION_REFUSED` for `localhost:8080`, Tomcat is not running or is using another port. Confirm that `target/recipehub.war` has been copied into Tomcat's `webapps` directory, start Tomcat with `bin\startup.bat`, wait for deployment to finish, and reload `/recipehub/`. A successful Maven build alone does not start the web server. The supplied launcher uses a project-local Tomcat base and the file-backed `data\recipehub` database.

## Project structure

```text
src/main/java/com/recipehub/
  model/       User, Recipe, Review, Role
  dao/         DAOs, HikariCP configuration, schema initialization and credential migration
  service/     RecipeService and validation rules
  servlet/     CSRF filter, auth/admin/recipe servlets and lifecycle listener
src/main/resources/schema.sql
src/main/webapp/  index.html, api-client.js, app.js, styles.css
docs/             architecture, ER diagram, presentation assets and marking evidence
scripts/          deployment utilities and presentation generator
```

Public GitHub repository: https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project
