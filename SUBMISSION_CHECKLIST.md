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
- [x] Team Insidious details recorded in the README and final presentation.
- [x] Build completed successfully with Java 17 and Maven compiler release 17.
- [x] Live local deployment smoke checks passed after configuring `RECIPEHUB_ADMIN_PASSWORD`; demo credentials are no longer used.

## Before portal submission

1. Java compatibility is satisfied through Java 17 with Maven compiler release 17.
2. `mvn clean verify` passes locally with Java 17 and targets Java 17. Repeat deployment testing with a deployment-specific admin secret before submission.
3. Confirm all final-review changes are committed and pushed to the public repository; local H2 databases, backups and secrets must remain excluded.
4. The exact public GitHub URL is included in the README and regenerated presentation.
5. To evidence Teamwork & Collaboration, have each collaborator complete and submit a real, scoped change from their own GitHub account; review and merge the PRs, then add a truthful contribution summary.
6. Rerun the complete live user/admin workflow after the asynchronous activity-log change, including recipe submission, review, moderation, account/settings changes and checking that the admin activity feed receives the resulting entries. Isolated deployment smoke checks passed, but this full workflow remains outstanding.
7. Submit the regenerated presentation PDF and public repository URL through the student portal.

## Verification status in this workspace

- `pom.xml` is configured with `<maven.compiler.release>17</maven.compiler.release>`.
- `mvn clean verify` passes with 28 tests, 0 failures and 0 errors; the build targets Java 17-compatible bytecode.
- The latest built WAR has not been redeployed to the existing Tomcat instance after the final test changes; deployment requires a separately configured administrator secret.
- Open the final PDF in a PDF viewer and check each slide before portal upload.
- The deployment-path failure found during this audit is fixed: `DatabaseConnection` accepts `-Drecipehub.db`, and the launcher uses a project-local Tomcat base plus `data\recipehub`.

## Review 2 rubric check

- Code Quality & Testing: the latest clean verification passes 28 tests, including CSRF issue/accept/reject, recipe/review authorization and validation, admin role checks and mutation access control, credential migration, transaction rollback and concurrent JDBC flows.
- Teamwork & Collaboration: team identities are present, but individual contribution evidence must come from actual collaborator-authored commits or reviewed pull requests.
- Innovation / Extra Effort: bilingual discovery, source-attributed recipe imagery, moderated contributions, asynchronous activity logging and repeatable deployment scripts.
- This is a Java web project; use the web-based Review 2 rubric.
