package com.recipehub.dao;

import com.recipehub.service.PasswordHasher;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

final class LegacyCredentialMigration {
  private static final SecureRandom RANDOM = new SecureRandom();

  private LegacyCredentialMigration() {}

  static void migrate(Connection connection) throws SQLException {
    if (settingExists(connection, "credential_migration_v1")) return;
    boolean autoCommit = connection.getAutoCommit();
    connection.setAutoCommit(false);
    try {
      List<StoredCredential> credentials = new ArrayList<>();
      try (PreparedStatement select = connection.prepareStatement(
          "SELECT id,email,password_hash FROM users");
           ResultSet rows = select.executeQuery()) {
        while (rows.next()) {
          credentials.add(new StoredCredential(rows.getLong("id"), rows.getString("email"),
            rows.getString("password_hash")));
        }
      }
      try (PreparedStatement update = connection.prepareStatement(
          "UPDATE users SET password_hash=? WHERE id=?")) {
        for (StoredCredential credential : credentials) {
          String hash = credential.passwordHash().startsWith("pbkdf2$")
            ? credential.passwordHash()
            : PasswordHasher.hash(credential.passwordHash());
          if ("demo@recipehub.dev".equalsIgnoreCase(credential.email())
              || "admin@recipehub.dev".equalsIgnoreCase(credential.email())) {
            hash = PasswordHasher.hash(randomPassword());
          }
          if (!hash.equals(credential.passwordHash())) {
            update.setString(1, hash);
            update.setLong(2, credential.id());
            update.addBatch();
          }
        }
        update.executeBatch();
      }
      try (PreparedStatement rename = connection.prepareStatement(
          "UPDATE users SET name='RecipeHub Kitchen',email='catalog@recipehub.invalid' " +
          "WHERE LOWER(email)='demo@recipehub.dev'")) {
        rename.executeUpdate();
      }
      setSetting(connection, "credential_migration_v1", "complete");
      connection.commit();
    } catch (SQLException | RuntimeException exception) {
      connection.rollback();
      throw exception;
    } finally {
      connection.setAutoCommit(autoCommit);
    }
  }

  static boolean settingExists(Connection connection, String key) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(
        "SELECT 1 FROM app_settings WHERE setting_key=?")) {
      statement.setString(1, key);
      try (ResultSet result = statement.executeQuery()) {
        return result.next();
      }
    }
  }

  static void setSetting(Connection connection, String key, String value) throws SQLException {
    try (PreparedStatement update = connection.prepareStatement(
        "UPDATE app_settings SET setting_value=? WHERE setting_key=?")) {
      update.setString(1, value);
      update.setString(2, key);
      if (update.executeUpdate() == 0) {
        try (PreparedStatement insert = connection.prepareStatement(
            "INSERT INTO app_settings(setting_key,setting_value) VALUES(?,?)")) {
          insert.setString(1, key);
          insert.setString(2, value);
          insert.executeUpdate();
        }
      }
    }
  }

  private static String randomPassword() {
    byte[] bytes = new byte[32];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private record StoredCredential(long id, String email, String passwordHash) {}
}
