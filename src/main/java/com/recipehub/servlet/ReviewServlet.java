package com.recipehub.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.recipehub.dao.ReviewDAO;
import com.recipehub.service.ActivityLogService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/reviews/*")
public class ReviewServlet extends HttpServlet {
  private final ReviewDAO dao = new ReviewDAO();
  private final ObjectMapper json = new ObjectMapper();

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    if ("DELETE".equals(req.getMethod())) {
      doDelete(req, res);
      return;
    }
    super.service(req, res);
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    try {
      if ("true".equals(req.getParameter("mine"))) {
        Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
        if (!(id instanceof Long userId)) {
          writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "Sign in to view your reviews");
          return;
        }
        res.setContentType("application/json");
        json.writeValue(res.getWriter(), dao.byUser(userId));
        return;
      }
      long recipeId = recipeId(req);
      List<Map<String, Object>> reviews = dao.list(recipeId).stream()
        .map(review -> Map.<String, Object>of(
          "id", review.id(),
          "recipeId", review.recipeId(),
          "userId", review.userId(),
          "userName", review.userName(),
          "rating", review.rating(),
          "comment", review.comment(),
          "createdAt", review.createdAt().toString()
        ))
        .toList();
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), reviews);
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Choose a valid recipe");
    } catch (SQLException e) {
      getServletContext().log("Unable to load recipe reviews", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Recipe reviews are temporarily unavailable");
    }
  }

  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
    Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
    if (!(id instanceof Long userId)) {
      writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "Sign in to remove your review");
      return;
    }
    String path = req.getPathInfo();
    if (path == null || !path.matches("/\\d+")) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Choose a valid review");
      return;
    }
    try {
      dao.deleteOwned(Long.parseLong(path.substring(1)), userId);
      recordActivity(userId, "deleted a recipe review");
      res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to delete user review", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to delete your review");
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
    if (!(id instanceof Long userId)) {
      res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Please log in to leave a review");
      return;
    }
    Map<?, ?> body;
    try {
      body = json.readValue(req.getReader(), Map.class);
    } catch (JsonProcessingException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain valid JSON");
      return;
    }
    if (body == null) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain a review");
      return;
    }
    long recipeId;
    try {
      recipeId = recipeId(req);
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Choose a valid recipe");
      return;
    }
    int rating;
    Object rawComment = body.get("comment");
    if (!(rawComment instanceof String comment) || comment.isBlank() || comment.length() > 500) {
      writeError(res, 422, "Review comment must contain 1 to 500 characters");
      return;
    }
    try {
      rating = Integer.parseInt(String.valueOf(body.get("rating")));
    } catch (NumberFormatException e) {
      writeError(res, 422, "Choose a rating between 1 and 5");
      return;
    }
    if (rating < 1 || rating > 5) {
      writeError(res, 422, "Choose a rating between 1 and 5");
      return;
    }
    try {
      dao.save(recipeId, userId, rating, comment);
      recordActivity(userId, "reviewed recipe " + recipeId);
      res.setStatus(HttpServletResponse.SC_CREATED);
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("message", "Review saved"));
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to save recipe review", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to save your review");
    }
  }

  private long recipeId(HttpServletRequest req) {
    String path = req.getPathInfo();
    if (path == null || !path.matches("/\\d+")) {
      throw new IllegalArgumentException("Invalid recipe ID");
    }
    long id = Long.parseLong(path.substring(1));
    if (id < 1) {
      throw new IllegalArgumentException("Invalid recipe ID");
    }
    return id;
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
}
