# RecipeHub submission checklist

## Completed in this workspace

- [x] Java web classification is explicit. Rubric B applies.
- [x] User discovery, sharing, profile-ready flow, rating/review API and recipe history data model.
- [x] Admin console with pending recipe review, account CRUD/role management, registration settings, rating statistics and activity log.
- [x] Core Java thread requirement covered by asynchronous activity-log processing with a bounded `ExecutorService`, explicit `Runnable` work items, worker `Thread`s and clean shutdown.
- [x] JDBC/H2 schema, foreign keys, rating constraint, prepared statements and randomized catalog-owner credentials.
- [x] Responsive UI with English/Hindi switching, search, category/region/country/dietary filters, image-backed recipe cards, mobile navigation, modal forms and toast feedback.
- [x] User review history and deletion, PBKDF2 password hashing, transactional migration of legacy plaintext credentials, and no plaintext authentication fallback.
- [x] README with setup, requirements, secret provisioning, reproducible build/test instructions and deployment configuration.
- [x] Session-bound CSRF validation for state-changing API requests and secure session-cookie attributes.
- [x] HikariCP JDBC pooling with environment-based H2 credentials and pool sizing.
- [x] Servlet authorization, CSRF, credential migration, transaction rollback and concurrent registration tests.
- [x] Architecture and ER documentation.
- [x] GitHub Actions Maven verification workflow for pushes and pull requests.
- [x] Large frontend translation logic and database bootstrap/catalog responsibilities separated into focused source files.
- [x] Generated Tomcat snapshot, local database, compiled classes, logs, Python cache and rendered slide images removed from tracked `work/`; presentation generator retained under `scripts/`.
- [x] Regenerate the final presentation PDF from the updated presentation content so the new concurrency feature appears in the submitted deck.
- [x] Team Insidious details recorded in the README and final presentation.
- [x] Build completed successfully on JDK 21.0.12 with Maven compiler release 17.
- [x] Live local deployment smoke checks passed after configuring `RECIPEHUB_ADMIN_PASSWORD`; demo credentials are no longer used.

## Before portal submission

1. Java compatibility is satisfied through the Java 17+ runtime requirement and Maven compiler release 17.
2. `mvn clean verify` passes locally on JDK 21.0.12 and targets Java 17. Repeat deployment testing with a deployment-specific admin secret before submission.
3. Confirm all final-review changes are committed and pushed to the public repository; local H2 databases, backups and secrets must remain excluded.
4. The exact public GitHub URL is included in the README and regenerated presentation.
5. To evidence Teamwork & Collaboration, have each collaborator complete and submit a real, scoped change from their own GitHub account; review and merge the PRs, then add a truthful contribution summary.
6. The final WAR passed an isolated Tomcat end-to-end check using temporary H2: user registration, recipe submission/history, admin sign-in/moderation/dashboard, and review submission/listing. Admin dashboard/activity/settings behavior is also covered by an authenticated servlet integration test against isolated H2. Before portal submission, sign in to the persistent deployment and confirm its own activity feed and account/settings workflow; the admin password is intentionally not stored in this repository.
7. Submit the regenerated presentation PDF and public repository URL through the student portal.

## Verification status in this workspace

- `pom.xml` is configured with `<maven.compiler.release>17</maven.compiler.release>`.
- `mvn clean verify` passes with 33 tests, 0 failures and 0 errors; the build targets Java 17-compatible bytecode.
- GitHub Actions Java CI passed on `main` for the final commit, running the same Maven verification on pushes and pull requests.
- The final WAR passed an isolated Tomcat end-to-end check using disposable H2. The latest WAR is also deployed to the persistent local Tomcat; the homepage and recipes API return HTTP 200, and the unwanted image-less recipe has been removed.
- The regenerated 8-slide PDF has been visually reviewed in the browser; all slides render without visible clipping or overflow.
- The deployment-path failure found during this audit is fixed: `DatabaseConnection` accepts `-Drecipehub.db`, and the launcher uses a project-local Tomcat base plus `data\recipehub`.
- The existing persistent localhost deployment returns HTTP 200 for the homepage and recipes API; an unauthenticated admin API request correctly returns HTTP 403. The authenticated dashboard/settings flow was exercised by the integration test using a disposable in-memory database, not the persistent admin account.
- Browser smoke testing after redeployment rendered all 86 recipes, switched between English and Hindi, and reported no JavaScript page errors.

## Review 1 rubric check

- Problem Understanding & Solution Design: user discovery and administrator moderation are documented as role-based workflows.
- Core Java Concepts: enums, records, collections/generics, exceptions, try-with-resources and bounded `ExecutorService` concurrency are implemented.
- Database Integration (JDBC): HikariCP and H2 provide connection pooling, prepared statements, constraints, migration and aggregate queries.
- Servlets & Web Integration: Jakarta Servlet 6 endpoints, JSON responses, CSRF enforcement and responsive browser integration are implemented and documented.

## Review 2 rubric check

- Code Quality & Testing: the latest clean verification passes 33 tests, including CSRF issue/accept/reject, recipe/review authorization and validation, admin role checks and mutation access control, credential migration, transaction rollback, concurrent JDBC flows, and admin dashboard/activity/settings/password-reset behavior.
- Teamwork & Collaboration: team identities are present, but individual contribution evidence must come from actual collaborator-authored commits or reviewed pull requests.
- Innovation / Extra Effort: bilingual discovery, source-attributed recipe imagery, moderated contributions, asynchronous activity logging and repeatable deployment scripts.
- This is a Java web project; use the web-based Review 2 rubric.


## Final GitHub verification

- Code and submission contents were verified against `main` at commit `380caf6c298006c11d43bd7618d237e199dfc572` on 2026-12-10.
- GitHub Actions **Java CI run #7** completed successfully for that code commit; documentation-only checklist commit `3383c8e160a108a9422c9bfe77710ae9c7d934ec` triggered CI run #8, which is currently in progress.
- The submission root contains source, tests, documentation, deployment scripts, the final presentation PDF, `.github/workflows/ci.yml`, `.gitignore`, `pom.xml`, `README.md`, and this checklist; generated workspaces, databases, compiled output, logs, backups, and secrets are excluded.
- Vartika Singh's commit remains reachable from `main`; the three contributor branches and `main` are present, with no `kuldeep-tyagi` branch.
- The latest `main` code commit has no Copilot co-author trailer.
- Manual portal step remaining: upload the public repository URL and final presentation PDF, then perform the final persistent-deployment sign-in check using a private administrator secret.
