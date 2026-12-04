package com.recipehub.dao;

import com.recipehub.model.Recipe;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {
  private static final String BASE = """
    SELECT r.*, u.name author_name, COALESCE(AVG(v.rating),0) rating, COUNT(v.id) review_count
    FROM recipes r JOIN users u ON u.id=r.author_id
    LEFT JOIN reviews v ON v.recipe_id=r.id
    """;

  private Recipe map(ResultSet row) throws SQLException {
    return new Recipe(
      row.getLong("id"), row.getLong("author_id"), row.getString("author_name"),
      row.getString("title"), row.getString("description"), row.getString("category"),
      row.getInt("prep_minutes"), row.getInt("cook_minutes"), row.getString("difficulty"),
      row.getString("image_url"), row.getString("image_source_url"),
      row.getString("ingredients"), row.getString("instructions"),
      row.getString("region"), row.getString("dietary_tags"), row.getString("status"),
      row.getDouble("rating"), row.getInt("review_count")
    );
  }

  public List<Recipe> search(String query, String category, String region, String diet) throws SQLException {
    List<Recipe> results = new ArrayList<>();
    StringBuilder sql = new StringBuilder(BASE)
      .append("WHERE r.status='APPROVED' AND ")
      .append("(LOWER(r.title) LIKE ? OR LOWER(r.description) LIKE ? OR LOWER(r.ingredients) LIKE ? ")
      .append("OR LOWER(r.instructions) LIKE ? OR LOWER(r.region) LIKE ? OR LOWER(r.dietary_tags) LIKE ?) ");
    if (!"all".equals(category)) sql.append("AND r.category=? ");
    if (!"all".equals(region)) sql.append("AND r.region=? ");
    if (!"all".equals(diet)) sql.append("AND LOWER(',' || r.dietary_tags || ',') LIKE ? ");
    sql.append("GROUP BY r.id,u.name ORDER BY r.created_at DESC,r.id");

    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql.toString())) {
      String term = "%" + (query == null ? "" : query.trim().toLowerCase()) + "%";
      int parameter = 1;
      for (int i = 0; i < 6; i++) statement.setString(parameter++, term);
      if (!"all".equals(category)) statement.setString(parameter++, category);
      if (!"all".equals(region)) statement.setString(parameter++, region);
      if (!"all".equals(diet)) statement.setString(parameter, "%," + diet.toLowerCase() + ",%");
      try (ResultSet rows = statement.executeQuery()) {
        while (rows.next()) results.add(map(rows));
      }
    }
    return results;
  }

  public List<Recipe> byAuthor(long authorId) throws SQLException {
    List<Recipe> results = new ArrayList<>();
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           BASE + "WHERE r.author_id=? GROUP BY r.id,u.name ORDER BY r.created_at DESC,r.id")) {
      statement.setLong(1, authorId);
      try (ResultSet rows = statement.executeQuery()) {
        while (rows.next()) results.add(map(rows));
      }
    }
    return results;
  }

  public List<Recipe> pending() throws SQLException {
    List<Recipe> results = new ArrayList<>();
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           BASE + "WHERE r.status='PENDING' GROUP BY r.id,u.name ORDER BY r.created_at DESC,r.id");
         ResultSet rows = statement.executeQuery()) {
      while (rows.next()) results.add(map(rows));
    }
    return results;
  }

  public List<Recipe> all() throws SQLException {
    List<Recipe> results = new ArrayList<>();
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           BASE + "GROUP BY r.id,u.name ORDER BY r.created_at DESC,r.id");
         ResultSet rows = statement.executeQuery()) {
      while (rows.next()) results.add(map(rows));
    }
    return results;
  }

  public void updateOwned(long recipeId, long authorId, Recipe recipe) throws SQLException {
    String sql = """
      UPDATE recipes SET title=?,description=?,category=?,prep_minutes=?,cook_minutes=?,difficulty=?,
        image_url=?,ingredients=?,instructions=?,region=?,dietary_tags=?,status='PENDING'
      WHERE id=? AND author_id=?
      """;
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, recipe.title());
      statement.setString(2, recipe.description());
      statement.setString(3, recipe.category());
      statement.setInt(4, recipe.prepMinutes());
      statement.setInt(5, recipe.cookMinutes());
      statement.setString(6, recipe.difficulty());
      statement.setString(7, recipe.imageUrl());
      statement.setString(8, recipe.ingredients());
      statement.setString(9, recipe.instructions());
      statement.setString(10, recipe.region());
      statement.setString(11, recipe.dietaryTags() == null ? "" : recipe.dietaryTags());
      statement.setLong(12, recipeId);
      statement.setLong(13, authorId);
      if (statement.executeUpdate() == 0) throw new IllegalArgumentException("Recipe not found");
    }
  }

  public void deleteOwned(long recipeId, long authorId) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "DELETE FROM recipes WHERE id=? AND author_id=?")) {
      statement.setLong(1, recipeId);
      statement.setLong(2, authorId);
      if (statement.executeUpdate() == 0) throw new IllegalArgumentException("Recipe not found");
    }
  }

  public void save(Recipe recipe) throws SQLException {
    String sql = """
      INSERT INTO recipes(author_id,title,description,category,prep_minutes,cook_minutes,difficulty,
        image_url,image_source_url,ingredients,instructions,region,dietary_tags,status)
      VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)
      """;
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setLong(1, recipe.authorId());
      statement.setString(2, recipe.title());
      statement.setString(3, recipe.description());
      statement.setString(4, recipe.category());
      statement.setInt(5, recipe.prepMinutes());
      statement.setInt(6, recipe.cookMinutes());
      statement.setString(7, recipe.difficulty());
      statement.setString(8, recipe.imageUrl());
      statement.setString(9, recipe.imageSource());
      statement.setString(10, recipe.ingredients());
      statement.setString(11, recipe.instructions());
      statement.setString(12, recipe.region());
      statement.setString(13, recipe.dietaryTags() == null ? "" : recipe.dietaryTags());
      statement.setString(14, "PENDING");
      statement.executeUpdate();
    }
  }

  public boolean moderate(long id, String status) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement("UPDATE recipes SET status=? WHERE id=?")) {
      statement.setString(1, status);
      statement.setLong(2, id);
      return statement.executeUpdate() > 0;
    }
  }
}
