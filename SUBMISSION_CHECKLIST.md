# RecipeHub submission checklist

## Completed in this workspace

- [x] Java web classification is explicit. Rubric B applies.
- [x] User discovery, sharing, profile-ready flow, rating/review API and recipe history data model.
- [x] Admin console with pending recipe review, account CRUD/role management, registration settings, rating statistics and activity log.
- [x] Core Java thread requirement covered by asynchronous activity-log processing with a bounded `ExecutorService`, explicit `Runnable` work items, worker `Thread`s and clean shutdown.
- [x] JDBC/H2 schema, foreign keys, rating constraint, prepared statements and seed accounts.
- [x] Responsive UI with English/Hindi switching, search, category/region/country/dietary filters, image-backed recipe cards, mobile navigation, modal forms and toast feedback.
- [x] User review history and deletion, PBKDF2 password hashing and legacy-password upgrade path.
- [x] README with setup, requirements, structure and demo accounts.
- [x] Architecture and ER documentation.
- [x] Regenerate the final presentation PDF from the updated presentation content so the new concurrency feature appears in the submitted deck.
- [x] Team Insidious details recorded in the README and final presentation.
- [x] Build completed successfully with Java 21 and Maven compiler release 17.
- [x] Running website manually verified at `http://localhost:8080/recipehub/`: user login, recipe submission, reviews, admin moderation, account management and registration settings work.
- [x] Fresh deployment smoke check: rebuilt WAR started on Tomcat 10.1.61 with the project-local writable H2 path; `/recipehub/`, `/admin.html`, `/api/auth`, `/api/recipes`, user login/session and admin dashboard returned successfully.

## Before portal submission

1. Java compatibility is satisfied through Java 21 with Maven compiler release 17.
2. Build and manual website verification are complete. Repeat deployment testing only if the target submission environment differs from the tested Tomcat instance.
3. Create a public GitHub repository and push this folder.
4. Add the exact accessible GitHub URL to the README and presentation.
5. Rerun the complete live user/admin workflow once after the asynchronous activity-log change, including recipe submission, review, moderation, account/settings changes and checking that the admin activity feed receives the resulting entries. The fresh smoke check is complete, but this full post-change workflow remains the final local verification item.
6. Submit the regenerated presentation PDF and repository URL through the student portal.

## Verification status in this workspace

- `pom.xml` is configured with `<maven.compiler.release>17</maven.compiler.release>`.
- The build completed successfully under Java 21 and produced Java 17-compatible bytecode.
- Manual verification completed at `http://localhost:8080/recipehub/` for the main user and admin workflows.
- Poppler is not installed on the current host, so rasterized slide-by-slide visual inspection remains pending.
- The deployment-path failure found during this audit is fixed: `DatabaseConnection` accepts `-Drecipehub.db`, and the launcher uses a project-local Tomcat base plus `data\recipehub`.

## Java Web-Based rubric check

- Solution design: covered by role journeys, responsive information architecture, ER documentation and documented request flow.
- Core Java: covered by records, enum roles, generics, validation, custom exceptions, try-with-resources, servlet inheritance, listener interface implementation, layered separation and asynchronous activity logging with `ExecutorService`, `Runnable` and managed worker threads.
- JDBC: covered by H2 bootstrap, schema constraints, prepared statements, aggregate ratings and moderation updates.
- Servlets and web integration: covered by JSON GET/POST/PATCH endpoints, session/role enforcement and browser `fetch()` integration.
- GUI rubric: not applicable because the project is browser-based, not Swing or JavaFX.
