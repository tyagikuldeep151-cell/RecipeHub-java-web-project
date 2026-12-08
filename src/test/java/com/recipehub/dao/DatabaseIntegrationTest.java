package com.recipehub.dao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipehub.model.Role;
import com.recipehub.model.User;
import com.recipehub.servlet.AdminServlet;
import com.recipehub.service.PasswordHasher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DatabaseIntegrationTest {
  static {
    System.setProperty("recipehub.db", "mem:recipehub-integration-tests");
    System.setProperty("recipehub.admin.bootstrap.disabled", "true");
  }

  private final UserDAO users = new UserDAO();

  @Test
  void startupDoesNotSeedPublicDemoCredentials() throws Exception {
    try (Connection connection = DatabaseConnection.open();
         Statement statement = connection.createStatement();
         ResultSet result = statement.executeQuery(
           "SELECT COUNT(*),SUM(CASE WHEN password_hash LIKE 'pbkdf2$%' THEN 1 ELSE 0 END) " +
           "FROM users WHERE LOWER(email) IN ('demo@recipehub.dev','admin@recipehub.dev')")) {
      result.next();
      assertEquals(0, result.getLong(1));
      assertEquals(0, result.getLong(2));
    }
    assertEquals(0, count("SELECT COUNT(*) FROM users WHERE password_hash='password'"));
  }

  @Test
  void startupMigrationConvertsLegacyPlaintextPasswordBeforeAuthentication() throws Exception {
    String email = "legacy-" + UUID.randomUUID() + "@example.test";
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "INSERT INTO users(name,email,password_hash,role,bio) VALUES('Legacy Cook',?,'legacy-password','USER','')")) {
      statement.setString(1, email);
      statement.executeUpdate();
    }
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "DELETE FROM app_settings WHERE setting_key='credential_migration_v1'")) {
      statement.executeUpdate();
    }

    try (Connection connection = DatabaseConnection.open()) {
      LegacyCredentialMigration.migrate(connection);
    }

    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "SELECT password_hash FROM users WHERE email=?")) {
      statement.setString(1, email);
      try (ResultSet result = statement.executeQuery()) {
        result.next();
        String stored = result.getString(1);
        assertTrue(stored.startsWith("pbkdf2$"));
        assertTrue(PasswordHasher.matches("legacy-password", stored));
      }
    }
    assertTrue(users.authenticate(email, "legacy-password").isPresent());
    users.delete(countId(email));
  }

  @Test
  void concurrentRegistrationEnforcesUniqueEmail() throws Exception {
    String email = "parallel-" + UUID.randomUUID() + "@example.test";
    int workers = 6;
    CountDownLatch ready = new CountDownLatch(workers);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(workers);
    List<Future<Boolean>> results = new ArrayList<>();
    try {
      for (int i = 0; i < workers; i++) {
        int worker = i;
        results.add(executor.submit(() -> {
          ready.countDown();
          start.await();
          try {
            users.create("Concurrent Cook " + worker, email, "test-password-long", Role.USER);
            return true;
          } catch (IllegalArgumentException duplicate) {
            return false;
          }
        }));
      }
      ready.await();
      start.countDown();
      int created = 0;
      for (Future<Boolean> result : results) {
        if (result.get()) created++;
      }
      assertEquals(1, created);
    } finally {
      executor.shutdownNow();
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE email=?")) {
        statement.setString(1, email);
        statement.executeUpdate();
      }
    }
  }

  @Test
  void concurrentReviewsPreserveOneUniqueReviewPerCook() throws Exception {
    int workers = 12;
    var author = users.create("Stress Author", "stress-author-" + UUID.randomUUID() + "@example.test",
      "test-password-long", Role.USER);
    long recipeId;
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement recipe = connection.prepareStatement(
           "INSERT INTO recipes(author_id,title,description,category,prep_minutes,cook_minutes," +
           "difficulty,ingredients,instructions,status) VALUES(?,?,?,?,?,?,?,?,?,'APPROVED')",
           Statement.RETURN_GENERATED_KEYS)) {
      recipe.setLong(1, author.id());
      recipe.setString(2, "Concurrent stress recipe");
      recipe.setString(3, "Stress test recipe");
      recipe.setString(4, "Dinner");
      recipe.setInt(5, 5);
      recipe.setInt(6, 10);
      recipe.setString(7, "Easy");
      recipe.setString(8, "Ingredient");
      recipe.setString(9, "Method");
      recipe.executeUpdate();
      try (ResultSet keys = recipe.getGeneratedKeys()) {
        keys.next();
        recipeId = keys.getLong(1);
      }
    }

    CountDownLatch ready = new CountDownLatch(workers);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(workers);
    List<User> reviewUsers = new ArrayList<>();
    try {
      for (int i = 0; i < workers; i++) {
        reviewUsers.add(users.create("Stress Cook " + i,
          "stress-cook-" + i + "-" + UUID.randomUUID() + "@example.test",
          "test-password-long", Role.USER));
      }
      ReviewDAO reviews = new ReviewDAO();
      List<Future<?>> results = new ArrayList<>();
      for (var cook : reviewUsers) {
        results.add(executor.submit(() -> {
          try {
            ready.countDown();
            start.await();
            reviews.save(recipeId, cook.id(), 4, "Concurrent review");
            return null;
          } catch (Exception exception) {
            throw new RuntimeException(exception);
          }
        }));
      }
      ready.await();
      start.countDown();
      for (Future<?> result : results) result.get();
      assertEquals(workers, count("SELECT COUNT(*) FROM reviews WHERE recipe_id=" + recipeId));
    } finally {
      executor.shutdownNow();
      for (var cook : reviewUsers) {
        users.delete(cook.id());
      }
      users.delete(author.id());
    }
  }

  @Test
  void reviewsCanOnlyBeSavedForApprovedRecipes() throws Exception {
    User author = users.create("Pending Author", "pending-author-" + UUID.randomUUID() + "@example.test",
      "test-password-long", Role.USER);
    long recipeId;
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement recipe = connection.prepareStatement(
           "INSERT INTO recipes(author_id,title,description,category,prep_minutes,cook_minutes," +
           "difficulty,ingredients,instructions,status) VALUES(?,?,?,?,?,?,?,?,?,'PENDING')",
           Statement.RETURN_GENERATED_KEYS)) {
      recipe.setLong(1, author.id());
      recipe.setString(2, "Pending review recipe");
      recipe.setString(3, "This recipe is awaiting moderation");
      recipe.setString(4, "Dinner");
      recipe.setInt(5, 5);
      recipe.setInt(6, 10);
      recipe.setString(7, "Easy");
      recipe.setString(8, "Ingredient");
      recipe.setString(9, "Method");
      recipe.executeUpdate();
      try (ResultSet keys = recipe.getGeneratedKeys()) {
        keys.next();
        recipeId = keys.getLong(1);
      }
    }

    ReviewDAO reviews = new ReviewDAO();
    try {
      assertThrows(IllegalArgumentException.class,
        () -> reviews.save(recipeId, author.id(), 5, "Not approved yet"));
      assertThrows(IllegalArgumentException.class,
        () -> reviews.save(Long.MAX_VALUE, author.id(), 5, "Missing recipe"));
      assertEquals(0, count("SELECT COUNT(*) FROM reviews WHERE recipe_id=" + recipeId));
    } finally {
      users.delete(author.id());
    }
  }

  @Test
  void moderationReportsWhenRecipeDoesNotExist() throws Exception {
    assertFalse(new RecipeDAO().moderate(Long.MAX_VALUE, "APPROVED"));
  }

  @Test
  void administratorCanLoadActivityFeedAndUpdateRegistrationSettings() throws Exception {
    User admin = users.create("Dashboard Test Admin",
      "dashboard-admin-" + UUID.randomUUID() + "@example.test", "test-password-long", Role.ADMIN);
    String originalSetting;
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "SELECT setting_value FROM app_settings WHERE setting_key='registration_enabled'");
         ResultSet result = statement.executeQuery()) {
      result.next();
      originalSetting = result.getString(1);
    }

    try {
      boolean registrationEnabled = !Boolean.parseBoolean(originalSetting);
      HttpServletRequest patchRequest = adminRequest(admin, "PATCH", "/settings",
        "{\"registrationEnabled\":" + registrationEnabled + "}");
      HttpServletResponse patchResponse = mock(HttpServletResponse.class);

      new AdminServlet().service(patchRequest, patchResponse);

      verify(patchResponse).setStatus(HttpServletResponse.SC_NO_CONTENT);
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement(
             "SELECT setting_value FROM app_settings WHERE setting_key='registration_enabled'");
           ResultSet result = statement.executeQuery()) {
        result.next();
        assertEquals(Boolean.toString(registrationEnabled), result.getString(1));
      }

      StringWriter responseBody = new StringWriter();
      HttpServletResponse dashboardResponse = mock(HttpServletResponse.class);
      when(dashboardResponse.getWriter()).thenReturn(new PrintWriter(responseBody));
      new AdminServlet().service(adminRequest(admin, "GET", null, null), dashboardResponse);

      JsonNode dashboard = new ObjectMapper().readTree(responseBody.toString());
      assertEquals(Boolean.toString(registrationEnabled),
        dashboard.path("settings").path("registration_enabled").asText());
      assertTrue(dashboard.path("activity").findValuesAsText("action").stream()
        .anyMatch(action -> action.equals(
          "Set new account registration " + (registrationEnabled ? "enabled" : "disabled"))));
      assertTrue(dashboard.path("users").findValuesAsText("email").contains(admin.email()));
    } finally {
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement setting = connection.prepareStatement(
             "UPDATE app_settings SET setting_value=? WHERE setting_key='registration_enabled'");
           PreparedStatement activity = connection.prepareStatement(
             "DELETE FROM activity_log WHERE actor_id=?")) {
        setting.setString(1, originalSetting);
        setting.executeUpdate();
        activity.setLong(1, admin.id());
        activity.executeUpdate();
      }
      users.delete(admin.id());
    }
  }

  @Test
  void administratorCanResetUserPasswordButUnauthenticatedRequestCannot() throws Exception {
    User admin = users.create("Password Reset Admin",
      "password-reset-admin-" + UUID.randomUUID() + "@example.test", "admin-password-original", Role.ADMIN);
    User member = users.create("Password Reset User",
      "password-reset-user-" + UUID.randomUUID() + "@example.test", "user-password-original", Role.USER);
    String newPassword = "new-password-for-user";

    try {
      HttpServletResponse response = mock(HttpServletResponse.class);
      new AdminServlet().service(adminRequest(admin, "POST", "/users/" + member.id() + "/password",
        "{\"password\":\"" + newPassword + "\"}"), response);

      verify(response).setStatus(HttpServletResponse.SC_NO_CONTENT);
      assertTrue(users.authenticate(member.email(), newPassword).isPresent());
      assertTrue(users.authenticate(member.email(), "user-password-original").isEmpty());

      HttpServletResponse invalidResponse = mock(HttpServletResponse.class);
      new AdminServlet().service(adminRequest(admin, "POST", "/users/" + member.id() + "/password",
        "{\"password\":\"short\"}"), invalidResponse);
      verify(invalidResponse).sendError(
        HttpServletResponse.SC_BAD_REQUEST, "Password must be between 8 and 128 characters");
      assertTrue(users.authenticate(member.email(), newPassword).isPresent());

      HttpSession memberSession = mock(HttpSession.class);
      when(memberSession.getAttribute("userId")).thenReturn(member.id());
      when(memberSession.getAttribute("role")).thenReturn("USER");
      HttpServletRequest nonAdminRequest = mock(HttpServletRequest.class);
      when(nonAdminRequest.getMethod()).thenReturn("POST");
      when(nonAdminRequest.getPathInfo()).thenReturn("/users/" + member.id() + "/password");
      when(nonAdminRequest.getSession(false)).thenReturn(memberSession);
      HttpServletResponse nonAdminResponse = mock(HttpServletResponse.class);
      new AdminServlet().service(nonAdminRequest, nonAdminResponse);

      verify(nonAdminResponse).sendError(
        HttpServletResponse.SC_FORBIDDEN, "Sign in with an admin account to continue");
      assertTrue(users.authenticate(member.email(), newPassword).isPresent());
    } finally {
      users.delete(member.id());
      users.delete(admin.id());
    }
  }

  @Test
  void accountDeletionRollsBackEarlierDeletesWhenForeignKeyBlocksCommit() throws Exception {
    var user = users.create("Rollback Cook", "rollback-" + UUID.randomUUID() + "@example.test",
      "test-password-long", Role.USER);
    long recipeId;
    try (Connection connection = DatabaseConnection.open();
         Statement statement = connection.createStatement()) {
      statement.execute("CREATE TABLE IF NOT EXISTS test_delete_guard " +
        "(user_id BIGINT NOT NULL REFERENCES users(id))");
      try (PreparedStatement recipe = connection.prepareStatement(
          "INSERT INTO recipes(author_id,title,description,category,prep_minutes,cook_minutes," +
          "difficulty,ingredients,instructions,status) VALUES(?,?,?,?,?,?,?,?,?,'APPROVED')",
          Statement.RETURN_GENERATED_KEYS)) {
        recipe.setLong(1, user.id());
        recipe.setString(2, "Rollback recipe");
        recipe.setString(3, "Integration test recipe");
        recipe.setString(4, "Dinner");
        recipe.setInt(5, 5);
        recipe.setInt(6, 10);
        recipe.setString(7, "Easy");
        recipe.setString(8, "Ingredient");
        recipe.setString(9, "Method");
        recipe.executeUpdate();
        try (ResultSet keys = recipe.getGeneratedKeys()) {
          keys.next();
          recipeId = keys.getLong(1);
        }
      }
      try (PreparedStatement review = connection.prepareStatement(
          "INSERT INTO reviews(recipe_id,user_id,rating,comment) VALUES(?,?,5,'Rollback test')")) {
        review.setLong(1, recipeId);
        review.setLong(2, user.id());
        review.executeUpdate();
      }
      try (PreparedStatement guard = connection.prepareStatement(
          "INSERT INTO test_delete_guard(user_id) VALUES(?)")) {
        guard.setLong(1, user.id());
        guard.executeUpdate();
      }
    }

    assertThrows(SQLException.class, () -> users.delete(user.id()));
    assertEquals(1, count("SELECT COUNT(*) FROM users WHERE id=" + user.id()));
    assertEquals(1, count("SELECT COUNT(*) FROM recipes WHERE id=" + recipeId));
    assertEquals(1, count("SELECT COUNT(*) FROM reviews WHERE recipe_id=" + recipeId));

    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement("DELETE FROM test_delete_guard WHERE user_id=?")) {
      statement.setLong(1, user.id());
      statement.executeUpdate();
    }
    users.delete(user.id());
  }

  private long count(String sql) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         Statement statement = connection.createStatement();
         ResultSet result = statement.executeQuery(sql)) {
      result.next();
      return result.getLong(1);
    }
  }

  private long countId(String email) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement("SELECT id FROM users WHERE email=?")) {
      statement.setString(1, email);
      try (ResultSet result = statement.executeQuery()) {
        if (!result.next()) throw new SQLException("Test user disappeared before cleanup");
        return result.getLong(1);
      }
    }
  }

  private static HttpServletRequest adminRequest(User admin, String method, String path, String body)
      throws Exception {
    HttpSession session = mock(HttpSession.class);
    when(session.getAttribute("userId")).thenReturn(admin.id());
    when(session.getAttribute("role")).thenReturn("ADMIN");
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getMethod()).thenReturn(method);
    when(request.getPathInfo()).thenReturn(path);
    when(request.getSession(false)).thenReturn(session);
    if (body != null) {
      when(request.getReader()).thenReturn(new BufferedReader(new StringReader(body)));
    }
    return request;
  }
}
