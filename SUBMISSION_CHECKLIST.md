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
- [x] Regenerate the final presentation PDF from the updated presentation content so the new concurrency feature appears in the submitted deck.
- [x] Team Insidious details and merged collaborator contributions recorded in the README and final presentation.
- [x] GitHub Actions runs the Maven verification for pushes and pull requests.
- [x] Build completed successfully on JDK 21.0.12 with Maven compiler release 17.
- [x] Live local deployment smoke checks passed after configuring `RECIPEHUB_ADMIN_PASSWORD`; demo credentials are no longer used.

## Before portal submission

1. Java compatibility is satisfied through the Java 17+ runtime requirement and Maven compiler release 17.
2. `mvn clean verify` passes locally on JDK 21.0.12 and targets Java 17. Repeat deployment testing with a deployment-specific admin secret before submission.
3. Confirm final-review changes are merged to the public repository; local H2 databases, backups and secrets must remain excluded.
4. The exact public GitHub URL is included in the README and regenerated presentation.
5. Teamwork evidence is available in merged pull requests #2 (Vartika: accessible recipe search), #3 (Vedika: shareable recipe links), and #4 (Harshit: review validation, regression tests, and submission verification). Keep contribution descriptions aligned with the actual PRs.
6. The final WAR passed an isolated Tomcat end-to-end check using temporary H2: user registration, recipe submission/history, admin sign-in/moderation/dashboard, and review submission/listing. Before portal submission, verify the asynchronous admin activity feed and full account/settings workflow on the persistent deployment.
7. Submit the regenerated presentation PDF and public repository URL through the student portal.

## Verification status in this workspace

- `pom.xml` is configured with `<maven.compiler.release>17</maven.compiler.release>`.
- `mvn clean verify` passes with 31 tests, 0 failures and 0 errors; the build targets Java 17-compatible bytecode.
- The final WAR passed an isolated Tomcat end-to-end check using disposable H2. The latest WAR is also deployed to the persistent local Tomcat; the homepage and recipes API return HTTP 200, and the unwanted image-less recipe has been removed.
- The regenerated 8-slide PDF has been visually reviewed in the browser; all slides render without visible clipping or overflow.
- The deployment-path failure found during this audit is fixed: `DatabaseConnection` accepts `-Drecipehub.db`, and the launcher uses a project-local Tomcat base plus `data\recipehub`.

## Review 2 rubric check

- Code Quality & Testing: the latest clean verification passes 31 tests, including CSRF issue/accept/reject, recipe/review authorization and validation, admin role checks and mutation access control, credential migration, transaction rollback and concurrent JDBC flows.
- Teamwork & Collaboration: merged collaborator-authored pull requests #2, #3, and #4 document scoped contributions by Vartika, Vedika, and Harshit.
- Innovation / Extra Effort: bilingual discovery, source-attributed recipe imagery, moderated contributions, asynchronous activity logging and repeatable deployment scripts.
- This is a Java web project; use the web-based Review 2 rubric.
