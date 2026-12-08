package com.recipehub.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipehub.dao.RecipeDAO;
import com.recipehub.dao.UserDAO;
import com.recipehub.dao.DatabaseConnection;
import com.recipehub.model.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/admin/*")
public class AdminServlet extends HttpServlet {
  private final RecipeDAO dao = new RecipeDAO();
  private final UserDAO users = new UserDAO();
  private final ObjectMapper json = new ObjectMapper();

  private boolean requireAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
    HttpSession session = req.getSession(false);
    Object sessionUserId = session == null ? null : session.getAttribute("userId");
    if (!(sessionUserId instanceof Long userId) || !"ADMIN".equals(session.getAttribute("role"))) {
      res.sendError(HttpServletResponse.SC_FORBIDDEN, "Sign in with an admin account to continue");
      return false;
    }
    try {
      if (users.findById(userId).filter(user -> user.role() == Role.ADMIN).isEmpty()) {
        session.invalidate();
        res.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access has been removed. Sign in again.");
        return false;
      }
    } catch (SQLException e) {
      getServletContext().log("Unable to verify administrator role", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to verify administrator access");
      return false;
    }
    return true;
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (!requireAdmin(req, res)) return;
    try {
      var allUsers = users.list();
      Map<String, Object> stats = new java.util.LinkedHashMap<>();
      stats.put("users", count("SELECT COUNT(*) FROM users"));
      stats.put("recipes", count("SELECT COUNT(*) FROM recipes WHERE status='APPROVED'"));
      stats.put("pendingRecipes", count("SELECT COUNT(*) FROM recipes WHERE status='PENDING'"));
      stats.put("reviews", count("SELECT COUNT(*) FROM reviews"));
      java.util.List<Map<String, Object>> submissions = new java.util.ArrayList<>();
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement(
             "SELECT CAST(created_at AS DATE) submission_day,COUNT(*) submission_count " +
             "FROM recipes WHERE created_at >= DATEADD('DAY',-6,CURRENT_DATE) " +
             "GROUP BY CAST(created_at AS DATE) ORDER BY submission_day");
           ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          submissions.add(Map.of(
            "date", result.getDate("submission_day").toString(),
            "count", result.getLong("submission_count")
          ));
        }
      }
      java.util.List<Map<String, Object>> ratingDistribution = new java.util.ArrayList<>();
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement(
             "SELECT rating,COUNT(*) rating_count FROM reviews GROUP BY rating ORDER BY rating");
           ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          ratingDistribution.add(Map.of("rating", result.getInt("rating"),
            "count", result.getLong("rating_count")));
        }
      }
      java.util.List<Map<String, Object>> comments = new java.util.ArrayList<>();
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement(
             "SELECT r.title recipe_title,u.name user_name,v.rating,v.comment,v.created_at " +
             "FROM reviews v JOIN recipes r ON r.id=v.recipe_id JOIN users u ON u.id=v.user_id " +
             "ORDER BY v.created_at DESC LIMIT 25");
           ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          comments.add(Map.of(
            "recipeTitle", result.getString("recipe_title"),
            "userName", result.getString("user_name"),
            "rating", result.getInt("rating"),
            "comment", result.getString("comment"),
            "createdAt", result.getTimestamp("created_at").toInstant().toString()
          ));
        }
      }
      java.util.List<Map<String, Object>> activity = new java.util.ArrayList<>();
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement(
             "SELECT a.action,a.created_at,u.name actor_name FROM activity_log a " +
             "LEFT JOIN users u ON u.id=a.actor_id ORDER BY a.created_at DESC LIMIT 20");
           ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          activity.add(Map.of(
            "action", result.getString("action"),
            "actorName", result.getString("actor_name") == null ? "System" : result.getString("actor_name"),
            "createdAt", result.getTimestamp("created_at").toString()
          ));
        }
      }
      Map<String, String> settings = new java.util.LinkedHashMap<>();
      try (Connection connection = DatabaseConnection.open();
           PreparedStatement statement = connection.prepareStatement(
             "SELECT setting_key,setting_value FROM app_settings");
           ResultSet result = statement.executeQuery()) {
        while (result.next()) settings.put(result.getString(1), result.getString(2));
      }
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of(
        "pendingRecipes", dao.pending(),
        "recipes", dao.all(),
        "users", allUsers,
        "stats", stats,
        "submissions", submissions,
        "ratingDistribution", ratingDistribution,
        "comments", comments,
        "activity", activity,
        "settings", settings
      ));
    } catch (SQLException e) {
      getServletContext().log("Unable to load admin data", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load admin data");
    }
  }

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    if ("PATCH".equals(req.getMethod())) {
      doPatch(req, res);
      return;
    }
    if ("POST".equals(req.getMethod())) {
      doPost(req, res);
      return;
    }
    if ("DELETE".equals(req.getMethod())) {
      doDelete(req, res);
      return;
    }
    super.service(req, res);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (!requireAdmin(req, res)) return;
    String path = req.getPathInfo();
    if (path != null && path.startsWith("/users/") && path.endsWith("/password")) {
      resetUserPassword(req, res, path);
      return;
    }
    if (!"/users".equals(path)) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose a valid admin action");
      return;
    }
    Map<?, ?> body;
    try {
      body = json.readValue(req.getReader(), Map.class);
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request must contain valid JSON");
      return;
    }
    String name = body == null || body.get("name") == null ? "" : String.valueOf(body.get("name")).trim();
    String email = body == null || body.get("email") == null ? "" : String.valueOf(body.get("email")).trim();
    String password = body == null || body.get("password") == null ? "" : String.valueOf(body.get("password"));
    String roleValue = body == null || body.get("role") == null ? "" : String.valueOf(body.get("role"));
    if (name.isBlank() || name.length() > 80 || !email.matches(
        "(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")
        || password.length() < 8 || password.length() > 128) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Enter a valid name, email, and password of at least 8 characters");
      return;
    }
    try {
      Role role = Role.valueOf(roleValue);
      var created = users.create(name, email, password, role);
      logActivity(req, "Created " + role.name().toLowerCase() + " account " + created.email());
      res.setStatus(HttpServletResponse.SC_CREATED);
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("user", created, "message", "Account created successfully"));
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to create account", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to create account");
    }
  }

  private void resetUserPassword(HttpServletRequest req, HttpServletResponse res, String path)
      throws IOException {
    long userId;
    try {
      String id = path.substring("/users/".length(), path.length() - "/password".length());
      userId = Long.parseLong(id);
    } catch (NumberFormatException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose a valid account");
      return;
    }
    Map<?, ?> body;
    try {
      body = json.readValue(req.getReader(), Map.class);
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request must contain valid JSON");
      return;
    }
    Object rawPassword = body == null ? null : body.get("password");
    if (!(rawPassword instanceof String password) || password.length() < 8 || password.length() > 128) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Password must be between 8 and 128 characters");
      return;
    }
    try {
      users.resetPassword(userId, password);
      logActivity(req, "Reset password for account " + userId);
      res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to reset account password", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to reset account password");
    }
  }

  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (!requireAdmin(req, res)) return;
    String path = req.getPathInfo();
    if (path == null) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose an item to delete");
      return;
    }
    try {
      if (path.startsWith("/users/")) {
        long userId = Long.parseLong(path.substring("/users/".length()));
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Long actorId && actorId == userId) {
          res.sendError(HttpServletResponse.SC_BAD_REQUEST, "You cannot delete your own administrator account");
          return;
        }
        users.delete(userId);
        logActivity(req, "Deleted account " + userId);
      } else if (path.startsWith("/recipes/")) {
        long recipeId = Long.parseLong(path.substring("/recipes/".length()));
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM recipes WHERE id=?")) {
          statement.setLong(1, recipeId);
          if (statement.executeUpdate() == 0) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND, "Recipe no longer exists");
            return;
          }
        }
        logActivity(req, "Deleted recipe " + recipeId);
      } else {
        res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose a valid item to delete");
        return;
      }
      res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose a valid account or recipe");
    } catch (SQLException e) {
      getServletContext().log("Unable to delete admin item", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to delete item");
    }
  }

  protected void doPatch(HttpServletRequest req, HttpServletResponse res) throws IOException {
    if (!requireAdmin(req, res)) return;
    Map<?, ?> body;
    try {
      body = json.readValue(req.getReader(), Map.class);
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request must contain valid JSON");
      return;
    }
    if (body == null) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request must contain a JSON object");
      return;
    }
    try {
      String path = req.getPathInfo();
      if (path == null || path.isBlank() || "/".equals(path)) {
        res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose an item to update");
        return;
      }
      if (path.startsWith("/users/")) {
        long userId = Long.parseLong(path.substring("/users/".length()));
        String name = body.get("name") == null ? "" : String.valueOf(body.get("name")).trim();
        String email = body.get("email") == null ? "" : String.valueOf(body.get("email")).trim();
        String roleValue = body.get("role") == null ? "" : String.valueOf(body.get("role"));
        if (name.isBlank() || name.length() > 80 || !email.matches(
            "(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")) {
          res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Enter a valid account name and email");
          return;
        }
        Role role = Role.valueOf(roleValue);
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Long actorId
            && actorId == userId && role != Role.ADMIN) {
          res.sendError(HttpServletResponse.SC_BAD_REQUEST, "You cannot remove your own administrator role");
          return;
        }
        users.updateAccount(userId, name, email, role);
        logActivity(req, "Updated account " + email + " (" + role.name() + ")");
        res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        return;
      }
      if ("/settings".equals(path)) {
        Object enabled = body.get("registrationEnabled");
        if (!(enabled instanceof Boolean value)) {
          res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Registration setting must be true or false");
          return;
        }
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(
               "UPDATE app_settings SET setting_value=? WHERE setting_key='registration_enabled'")) {
          statement.setString(1, value.toString());
          if (statement.executeUpdate() == 0) {
            throw new SQLException("The registration setting was not initialized");
          }
        }
        logActivity(req, "Set new account registration " + (value ? "enabled" : "disabled"));
        res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        return;
      }
      String status = String.valueOf(body.get("status"));
      if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
        res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose approve or reject");
        return;
      }
      long recipeId = Long.parseLong(path.substring(1));
      if (!dao.moderate(recipeId, status)) {
        res.sendError(HttpServletResponse.SC_NOT_FOUND, "Recipe no longer exists");
        return;
      }
      logActivity(req, status.toLowerCase() + " recipe " + recipeId);
      res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Admin update failed", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Admin update failed");
    }
  }

  private long count(String sql) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {
      if (!result.next()) throw new SQLException("Statistics query returned no result");
      return result.getLong(1);
    }
  }

  private void logActivity(HttpServletRequest req, String action) throws SQLException {
    HttpSession session = req.getSession(false);
    if (session == null || !(session.getAttribute("userId") instanceof Long actorId)) {
      throw new SQLException("Admin session expired before activity was recorded");
    }
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "INSERT INTO activity_log(actor_id,action) VALUES(?,?)")) {
      statement.setLong(1, actorId);
      statement.setString(2, action);
      statement.executeUpdate();
    }
  }
}
