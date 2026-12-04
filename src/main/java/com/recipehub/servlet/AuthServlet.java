package com.recipehub.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.recipehub.dao.UserDAO;
import com.recipehub.dao.DatabaseConnection;
import com.recipehub.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.recipehub.service.ActivityLogService;
import java.util.Map;
import java.util.Optional;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {
  private final UserDAO users = new UserDAO();
  private final ObjectMapper json = new ObjectMapper();

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    if ("PATCH".equals(req.getMethod())) {
      doPatch(req, res);
      return;
    }
    super.service(req, res);
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    HttpSession session = req.getSession(false);
    Object id = session == null ? null : session.getAttribute("userId");
    if (!(id instanceof Long userId)) {
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("authenticated", false));
      return;
    }
    try {
      Optional<User> user = users.findById(userId);
      if (user.isEmpty()) {
        session.invalidate();
        res.setContentType("application/json");
        json.writeValue(res.getWriter(), Map.of("authenticated", false));
        return;
      }
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("user", user.get()));
    } catch (Exception e) {
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load your account");
    }
  }

  protected void doPatch(HttpServletRequest req, HttpServletResponse res) throws IOException {
    HttpSession session = req.getSession(false);
    Object id = session == null ? null : session.getAttribute("userId");
    if (!(id instanceof Long userId) || !"USER".equals(session.getAttribute("role"))) {
      writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "Sign in with a user account to update your profile");
      return;
    }
    Map<?, ?> body;
    try {
      body = json.readValue(req.getReader(), Map.class);
    } catch (JsonProcessingException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain valid JSON");
      return;
    }
    String name = text(body == null ? null : body.get("name"));
    String email = text(body == null ? null : body.get("email"));
    String password = rawText(body == null ? null : body.get("password"));
    if (name.isBlank() || name.length() > 80 || !email.matches(
        "(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")
        || (!password.isBlank() && (password.length() < 8 || password.length() > 128))) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST,
        "Enter a valid name and email; a new password must be between 8 and 128 characters.");
      return;
    }
    try {
      User updated = users.updateProfile(userId, name, email, password);
      recordActivity(userId, "updated their profile");
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("user", updated, "message", "Profile updated successfully"));
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_CONFLICT, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to update user profile", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to update your profile");
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    Map<?, ?> body;
    try {
      body = json.readValue(req.getReader(), Map.class);
    } catch (JsonProcessingException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain valid JSON");
      return;
    }

    if (body == null) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain a JSON object");
      return;
    }

    String email = text(body.get("email"));
    String password = rawText(body.get("password"));
    boolean registering = "register".equals(body.get("action"));
    String portal = text(body.get("portal"));
    if (portal.isBlank()) portal = "user";
    if (!"user".equals(portal) && !"admin".equals(portal)) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Choose the user or admin sign-in page.");
      return;
    }
    if (registering && !"user".equals(portal)) {
      writeError(res, HttpServletResponse.SC_FORBIDDEN, "Admin accounts cannot be created from the user sign-up page.");
      return;
    }
    Optional<User> user;
    try {
      if (registering) {
        if (!registrationEnabled()) {
          writeError(res, HttpServletResponse.SC_FORBIDDEN, "New account registration is temporarily disabled.");
          return;
        }
        String name = text(body.get("name"));
        if (name.isBlank() || name.length() > 80 || !email.matches(
            "(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")
            || password.length() < 8 || password.length() > 128) {
          writeError(res, HttpServletResponse.SC_BAD_REQUEST,
            "Enter a valid name and email, and use a password between 8 and 128 characters.");
          return;
        }
        user = Optional.of(users.register(name, email, password));
      } else {
        if (email.isBlank() || password.isBlank() || password.length() > 128) {
          writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Email and password are required.");
          return;
        }
        user = users.authenticate(email, password);
      }
      if (user.isEmpty()) {
        writeError(res, HttpServletResponse.SC_UNAUTHORIZED,
          "Invalid email or password.");
        return;
      }
      String requiredRole = "admin".equals(portal) ? "ADMIN" : "USER";
      if (!requiredRole.equals(user.get().role().name())) {
        writeError(res, HttpServletResponse.SC_FORBIDDEN,
          "admin".equals(portal)
            ? "This account is not an administrator. Use the user sign-in page instead."
            : "This is an administrator account. Use the separate admin sign-in page.");
        return;
      }
      HttpSession session = req.getSession(true);
      req.changeSessionId();
      session.setAttribute("userId", user.get().id());
      session.setAttribute("role", user.get().role().name());
      res.setHeader(CsrfFilter.HEADER_NAME, CsrfFilter.rotate(session));
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of(
        "user", user.get(),
        "message", registering ? "Your account is ready. Welcome to RecipeHub!" : "Welcome back"
      ));
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_CONFLICT, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Authentication request failed", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
        "Sign-in is temporarily unavailable. Please try again.");
    }
  }

  private String text(Object value) {
    return value instanceof String text ? text.trim() : "";
  }

  private String rawText(Object value) {
    return value instanceof String text ? text : "";
  }

  private boolean registrationEnabled() throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "SELECT setting_value FROM app_settings WHERE setting_key='registration_enabled'");
         ResultSet result = statement.executeQuery()) {
      return result.next() && Boolean.parseBoolean(result.getString(1));
    }
  }

  private void recordActivity(long userId, String action) {
    ActivityLogService service = (ActivityLogService) getServletContext()
      .getAttribute(ActivityLogService.CONTEXT_ATTRIBUTE);
    if (service != null) {
      service.record(userId, action);
    }
  }

  private void writeError(HttpServletResponse res, int status, String message) throws IOException {
    res.setStatus(status);
    res.setContentType("application/json");
    json.writeValue(res.getWriter(), Map.of("error", message));
  }

  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse res) {
    HttpSession session = req.getSession(false);
    if (session != null) {
      session.invalidate();
    }
    res.setStatus(HttpServletResponse.SC_NO_CONTENT);
  }
}
