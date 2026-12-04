package com.recipehub.dao;

import com.recipehub.model.Review;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReviewDAO {
  public void save(long recipeId, long userId, int rating, String comment) throws SQLException {
    try (Connection connection = DatabaseConnection.open()) {
      boolean autoCommit = connection.getAutoCommit();
      connection.setAutoCommit(false);
      try {
        requireApprovedRecipe(connection, recipeId);
        try (PreparedStatement statement = connection.prepareStatement(
            "MERGE INTO reviews(recipe_id,user_id,rating,comment) KEY(recipe_id,user_id) VALUES(?,?,?,?)")) {
          statement.setLong(1, recipeId);
          statement.setLong(2, userId);
          statement.setInt(3, rating);
          statement.setString(4, comment);
          statement.executeUpdate();
        }
        connection.commit();
      } catch (SQLException | RuntimeException exception) {
        try {
          connection.rollback();
        } catch (SQLException rollbackException) {
          exception.addSuppressed(rollbackException);
        }
        throw exception;
      } finally {
        connection.setAutoCommit(autoCommit);
      }
    }
  }

  private void requireApprovedRecipe(Connection connection, long recipeId) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(
        "SELECT status FROM recipes WHERE id=? FOR UPDATE")) {
      statement.setLong(1, recipeId);
      try (ResultSet result = statement.executeQuery()) {
        if (!result.next() || !"APPROVED".equals(result.getString("status"))) {
          throw new IllegalArgumentException("Recipe is not available for review");
        }
      }
    }
  }

  public List<Review> list(long recipeId) throws SQLException {
    List<Review> reviews = new ArrayList<>();
    String sql = "SELECT v.id,v.recipe_id,v.user_id,u.name user_name,v.rating,v.comment,v.created_at " +
      "FROM reviews v JOIN users u ON u.id=v.user_id WHERE v.recipe_id=? ORDER BY v.created_at DESC";
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setLong(1, recipeId);
      try (ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          reviews.add(new Review(
            result.getLong("id"),
            result.getLong("recipe_id"),
            result.getLong("user_id"),
            result.getString("user_name"),
            result.getInt("rating"),
            result.getString("comment"),
            result.getTimestamp("created_at").toInstant()
          ));
        }
      }
    }
    return reviews;
  }

  public List<Map<String, Object>> byUser(long userId) throws SQLException {
    List<Map<String, Object>> reviews = new ArrayList<>();
    String sql = "SELECT v.id,v.recipe_id,r.title recipe_title,v.rating,v.comment,v.created_at " +
      "FROM reviews v JOIN recipes r ON r.id=v.recipe_id WHERE v.user_id=? ORDER BY v.created_at DESC";
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setLong(1, userId);
      try (ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          reviews.add(Map.of(
            "id", result.getLong("id"),
            "recipeId", result.getLong("recipe_id"),
            "recipeTitle", result.getString("recipe_title"),
            "rating", result.getInt("rating"),
            "comment", result.getString("comment"),
            "createdAt", result.getTimestamp("created_at").toInstant().toString()
          ));
        }
      }
    }
    return reviews;
  }

  public void deleteOwned(long reviewId, long userId) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "DELETE FROM reviews WHERE id=? AND user_id=?")) {
      statement.setLong(1, reviewId);
      statement.setLong(2, userId);
      if (statement.executeUpdate() == 0) {
        throw new IllegalArgumentException("Review not found");
      }
    }
  }
}
