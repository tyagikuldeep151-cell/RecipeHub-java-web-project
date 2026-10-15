package com.recipehub.dao;

import com.recipehub.model.Role;
import com.recipehub.model.User;
import com.recipehub.service.PasswordHasher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {
  public Optional<User> authenticate(String email, String password) throws SQLException {
    String sql = "SELECT id,name,email,role,bio,password_hash FROM users WHERE LOWER(email)=LOWER(?)";
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, email);
      try (ResultSet result = statement.executeQuery()) {
        if (!result.next() || !PasswordHasher.matches(password, result.getString("password_hash"))) {
          return Optional.empty();
        }
        long id = result.getLong("id");
        User user = map(result);
        String passwordHash = result.getString("password_hash");
        if (!passwordHash.startsWith("pbkdf2$")) {
          upgradeLegacyPassword(connection, id, PasswordHasher.hash(password));
        }
        return Optional.of(user);
      }
    }
  }

  private void upgradeLegacyPassword(Connection connection, long userId, String passwordHash) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(
        "UPDATE users SET password_hash=? WHERE id=?")) {
      statement.setString(1, passwordHash);
      statement.setLong(2, userId);
      statement.executeUpdate();
    }
  }

  public User register(String name, String email, String password) throws SQLException {
    return create(name, email, password, Role.USER);
  }

  public User create(String name, String email, String password, Role role) throws SQLException {
    String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "INSERT INTO users(name,email,password_hash,role,bio) VALUES(?,?,?,?, '')",
           Statement.RETURN_GENERATED_KEYS)) {
      statement.setString(1, name.trim());
      statement.setString(2, normalizedEmail);
      statement.setString(3, PasswordHasher.hash(password));
      statement.setString(4, role.name());
      statement.executeUpdate();
      try (ResultSet keys = statement.getGeneratedKeys()) {
        if (!keys.next()) throw new SQLException("The new account ID was not returned");
        return new User(keys.getLong(1), name.trim(), normalizedEmail, role, "");
      }
    } catch (SQLException e) {
      if ("23505".equals(e.getSQLState())) {
        throw new IllegalArgumentException("An account with that email already exists", e);
      }
      throw e;
    }
  }

  public Optional<User> findById(long id) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "SELECT id,name,email,role,bio FROM users WHERE id=?")) {
      statement.setLong(1, id);
      try (ResultSet result = statement.executeQuery()) {
        return result.next() ? Optional.of(map(result)) : Optional.empty();
      }
    }
  }

  public List<User> list() throws SQLException {
    List<User> users = new ArrayList<>();
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "SELECT id,name,email,role,bio FROM users ORDER BY created_at DESC");
         ResultSet result = statement.executeQuery()) {
      while (result.next()) users.add(map(result));
    }
    return users;
  }

  public void updateRole(long userId, Role role) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement("UPDATE users SET role=? WHERE id=?")) {
      statement.setString(1, role.name());
      statement.setLong(2, userId);
      if (statement.executeUpdate() == 0) {
        throw new IllegalArgumentException("The selected account no longer exists");
      }
    }
  }

  public void updateAccount(long userId, String name, String email, Role role) throws SQLException {
    String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "UPDATE users SET name=?,email=?,role=? WHERE id=?")) {
      statement.setString(1, name.trim());
      statement.setString(2, normalizedEmail);
      statement.setString(3, role.name());
      statement.setLong(4, userId);
      if (statement.executeUpdate() == 0) {
        throw new IllegalArgumentException("The selected account no longer exists");
      }
    } catch (SQLException e) {
      if ("23505".equals(e.getSQLState())) {
        throw new IllegalArgumentException("An account with that email already exists", e);
      }
      throw e;
    }
  }

  public User updateProfile(long userId, String name, String email, String password) throws SQLException {
        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        String sql = password.isBlank()
          ? "UPDATE users SET name=?,email=? WHERE id=?"
          : "UPDATE users SET name=?,email=?,password_hash=? WHERE id=?";
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
          statement.setString(1, name.trim());
          statement.setString(2, normalizedEmail);
          if (password.isBlank()) {
            statement.setLong(3, userId);
          } else {
            statement.setString(3, PasswordHasher.hash(password));
            statement.setLong(4, userId);
          }
          if (statement.executeUpdate() == 0) throw new IllegalArgumentException("Account no longer exists");
        } catch (SQLException e) {
          if ("23505".equals(e.getSQLState())) {
            throw new IllegalArgumentException("An account with that email already exists", e);
          }
          throw e;
        }
        return findById(userId).orElseThrow(() -> new SQLException("Updated account could not be loaded"));
      }

  public void delete(long userId) throws SQLException {
        try (Connection connection = DatabaseConnection.open()) {
          connection.setAutoCommit(false);
          try {
            try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM reviews WHERE user_id=? OR recipe_id IN (SELECT id FROM recipes WHERE author_id=?)")) {
              statement.setLong(1, userId);
              statement.setLong(2, userId);
              statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM recipes WHERE author_id=?")) {
              statement.setLong(1, userId);
              statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM activity_log WHERE actor_id=?")) {
              statement.setLong(1, userId);
              statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE id=?")) {
              statement.setLong(1, userId);
              if (statement.executeUpdate() == 0) throw new IllegalArgumentException("Account no longer exists");
            }
            connection.commit();
          } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
          } finally {
            connection.setAutoCommit(true);
          }
        }
      }

  private User map(ResultSet row) throws SQLException {
    return new User(
      row.getLong("id"), row.getString("name"), row.getString("email"),
      Role.valueOf(row.getString("role")), row.getString("bio")
    );
  }
}
