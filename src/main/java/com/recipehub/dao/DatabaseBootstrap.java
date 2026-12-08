package com.recipehub.dao;

import com.recipehub.service.PasswordHasher;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;

final class DatabaseBootstrap {
  private static final SecureRandom RANDOM = new SecureRandom();

  private DatabaseBootstrap() {}

  static long ensureCatalogOwner(Connection connection) throws SQLException {
    return ensureUser(connection, "RecipeHub Kitchen", "catalog@recipehub.invalid", "USER",
      "Sharing a curated collection of recipes.", randomPassword());
  }

  private static String setting(String property, String environment, String fallback) {
    String value = System.getProperty(property);
    if (value == null || value.isBlank()) value = System.getenv(environment);
    return value == null ? fallback : value;
  }

  private static long ensureUser(
      Connection connection, String name, String email, String role, String bio, String password)
      throws SQLException {
    try (PreparedStatement select = connection.prepareStatement("SELECT id FROM users WHERE email=?")) {
      select.setString(1, email);
      try (ResultSet result = select.executeQuery()) {
        if (result.next()) {
          return result.getLong(1);
        }
      }
    }
    try (PreparedStatement insert = connection.prepareStatement(
        "INSERT INTO users(name,email,password_hash,role,bio) VALUES(?,?,?,?,?)",
        Statement.RETURN_GENERATED_KEYS)) {
      insert.setString(1, name);
      insert.setString(2, email);
      insert.setString(3, PasswordHasher.hash(password));
      insert.setString(4, role);
      insert.setString(5, bio);
      insert.executeUpdate();
      try (ResultSet keys = insert.getGeneratedKeys()) {
        if (keys.next()) {
          return keys.getLong(1);
        }
      }
    }
    throw new SQLException("Could not create the RecipeHub catalog owner account");
  }

  static void bootstrapAdmin(Connection connection) throws SQLException {
    String password = setting("recipehub.admin.password", "RECIPEHUB_ADMIN_PASSWORD", null);
    if (password == null || password.isBlank()
        || Boolean.getBoolean("recipehub.admin.bootstrap.disabled")) return;
    if (password.length() < 16 || password.length() > 128) {
      throw new IllegalStateException("RECIPEHUB_ADMIN_PASSWORD must be between 16 and 128 characters.");
    }
    if (LegacyCredentialMigration.settingExists(connection, "admin_password_initialized")) return;

    ensureUser(connection, "RecipeHub Administrator", "admin@recipehub.dev", "ADMIN",
      "RecipeHub platform administrator.", password);
    try (PreparedStatement update = connection.prepareStatement(
        "UPDATE users SET password_hash=?,role='ADMIN' WHERE LOWER(email)='admin@recipehub.dev'")) {
      update.setString(1, PasswordHasher.hash(password));
      update.executeUpdate();
    }
    LegacyCredentialMigration.setSetting(connection, "admin_password_initialized", "complete");
  }

  private static String randomPassword() {
    byte[] bytes = new byte[32];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }
}
