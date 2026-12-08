# RecipeHub deployment and verification

## Reproducible local deployment

1. Install Java 17+, Maven 3.9+, and Apache Tomcat 10.1+.
2. Set `RECIPEHUB_ADMIN_PASSWORD` in the environment that will start Tomcat. Use a unique value of 16–128 characters; keep it in a secret manager or local environment, not in source control.
   Administrator bootstrap runs only once per database, while the `admin_password_initialized` setting is absent. Changing this variable after initialization does not reset the existing password; there is no default or retrievable admin credential. For local recovery, stop Tomcat and back up the database before using a controlled recovery procedure. Never alter bootstrap state on a shared or production database.
3. Build and run all unit and H2 integration tests:

   ```powershell
   mvn clean verify
   ```

4. Set `CATALINA_HOME` and start the application:

   ```powershell
   $env:CATALINA_HOME = 'C:\path\to\apache-tomcat-10.1'
   $env:RECIPEHUB_COOKIE_SECURE = 'false'
   powershell -ExecutionPolicy Bypass -File scripts\start-recipehub.ps1
   ```

   The launcher detects Java from `JAVA_HOME` or `PATH`, requires Java 17+, checks port 8080 before deploying, and waits for HTTP 200 from both the homepage and recipes API. It reports an existing healthy instance instead of launching a second Tomcat against the same database. If startup fails, inspect `runtime\tomcat-base\logs` and the launcher stdout/stderr logs; the launcher does not stop or replace another process automatically.

   Use `RECIPEHUB_COOKIE_SECURE=true` when Tomcat or a trusted reverse proxy serves HTTPS. The local launcher stores H2 under `data\recipehub`; configure `RECIPEHUB_DB_USER`, `RECIPEHUB_DB_PASSWORD`, and `recipehub.db.poolSize` as needed.

5. After the launcher reports a healthy deployment, open the homepage and admin console at `http://localhost:8080/recipehub/` and `http://localhost:8080/recipehub/admin.html`.
   A healthy homepage/API response confirms that the application started; it does not verify administrator authentication. Complete a private sign-in and confirm the admin dashboard loads before treating persistent admin access as verified.
   To replace a forgotten user password, use the admin console's **Manage accounts** table and **Set password** control. This requires an authenticated administrator session; passwords cannot be retrieved.

### Keep the local application available across VS Code sessions

The local Tomcat launcher runs independently of VS Code. To also restart RecipeHub automatically after Windows sign-in and recover if the app stops, install the per-user Startup shortcut and health watcher once:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\install-recipehub-autostart.ps1 `
  -TomcatHome 'C:\path\to\apache-tomcat-10.1'
```

The setup uses the current user's Startup folder and does not require administrator rights. Tomcat must be installed outside a temporary directory, and the project, Java installation, and database must remain available at their current paths. The watcher checks the homepage and recipes API every 10 seconds, restarts the app when it is unavailable, and writes recovery errors to `runtime\tomcat-base\logs\watchdog.log`. To uninstall automatic startup, remove `RecipeHub-Watchdog.lnk` from the current user's Startup folder. This cannot keep the app running while Windows is shut down or the user is signed out.

## API security smoke check

Use a cookie jar to retain the anonymous session and read the CSRF token returned by `GET /api/auth`:

```powershell
curl.exe -i -c cookies.txt -b cookies.txt http://localhost:8080/recipehub/api/auth
```

The response includes `X-CSRF-Token`. A state-changing request without this header should return HTTP 403. Include the token and the same cookie jar on sign-in, review, recipe, profile, and admin mutations. After successful login the server rotates the token and returns the new value in the response header.

Remove the local cookie jar after the check. It contains a session cookie and should not be committed.

## HTTPS deployment

Local HTTP is acceptable only for a loopback development environment. Public deployments must terminate HTTPS using either:

- a trusted PKCS#12 certificate configured with `scripts/configure-tomcat-https.ps1`, or
- a reverse proxy such as IIS, Nginx, or Caddy that forwards to Tomcat and sets `Strict-Transport-Security`, `X-Content-Type-Options`, and `X-Frame-Options`.

Example:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\configure-tomcat-https.ps1 `
  -TomcatHome 'C:\tomcat' `
  -KeystorePath 'C:\certs\recipehub.p12' `
  -KeystorePassword $env:RECIPEHUB_TLS_KEYSTORE_PASSWORD `
  -Alias recipehub `
  -HttpsPort 8443
```

The script does not create or guess certificates. Provision a certificate matching the real hostname and rotate it before expiry. Set `RECIPEHUB_COOKIE_SECURE=true` for HTTPS and do not serve a public password/session endpoint over plain HTTP.

## Latest verification evidence

- `mvn clean verify`: **32 tests passed, 0 failures, 0 errors**. The build targets Java 17 bytecode.
- Test coverage includes password hashing and rejection of plaintext authentication; transactional legacy credential migration; rejection of public demo accounts; servlet login/session rotation, role enforcement and input validation; CSRF issue/accept/reject behavior; approved-recipe-only reviews; unique-email registration and concurrent reviews; moderation of missing recipes; and account-delete rollback integrity.
- An isolated Tomcat 10.1.61 deployment of the final WAR passed an end-to-end workflow using a disposable H2 database and randomly generated admin secret: user registration, recipe submission/history, admin sign-in/moderation/dashboard, and review submission/listing. Homepage and API requests returned HTTP 200; the review was reflected in the admin dashboard statistics. Tomcat shut down cleanly, and the project database was not used.
- The isolated smoke-test credential and database were not persisted in the repository or the project's development database.
- The final WAR is running on local Tomcat 10.1.61 with the file-backed project H2 database. The homepage and recipes API return HTTP 200, the API serves 86 recipes, and an unauthenticated admin API request returns HTTP 403. Browser verification confirmed recipe rendering, English/Hindi switching, and no JavaScript page errors.
- Persistent authenticated admin feed/settings access remains a manual check because the existing admin credential is not stored in the repository. The same dashboard, activity-feed, and registration-settings flow passes an authenticated servlet integration test using disposable in-memory H2.
