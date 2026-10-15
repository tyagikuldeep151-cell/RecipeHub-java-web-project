package com.recipehub.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.recipehub.dao.RecipeDAO;
import com.recipehub.model.Recipe;
import com.recipehub.service.RecipeService;
import com.recipehub.service.ValidationException;
import com.recipehub.service.ActivityLogService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

@WebServlet("/api/recipes/*")
public class RecipeServlet extends HttpServlet {
  private final RecipeDAO dao = new RecipeDAO();
  private final RecipeService service = new RecipeService(dao);
  private final ObjectMapper json = new ObjectMapper();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    try {
      if ("true".equals(req.getParameter("mine"))) {
        Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
        if (!(id instanceof Long authorId)) {
          res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Please log in to view your recipes");
          return;
        }
        json.writeValue(res.getWriter(), dao.byAuthor(authorId));
        return;
      }
      json.writeValue(res.getWriter(), dao.search(
        req.getParameter("q"),
        Optional.ofNullable(req.getParameter("category")).orElse("all"),
        Optional.ofNullable(req.getParameter("region")).orElse("all"),
        Optional.ofNullable(req.getParameter("diet")).orElse("all")
      ));
    } catch (SQLException e) {
      getServletContext().log("Unable to load recipes", e);
      res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load recipes");
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
    if (!(id instanceof Long authorId)) {
      writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "Please log in to share a recipe");
      return;
    }
    try {
      Recipe submitted = json.readValue(req.getReader(), Recipe.class);
      if (submitted == null) {
        writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain a recipe");
        return;
      }
      Recipe recipe = new Recipe(
        0, authorId, null, submitted.title(), submitted.description(), submitted.category(),
        submitted.prepMinutes(), submitted.cookMinutes(), submitted.difficulty(),
        submitted.imageUrl(), null, submitted.ingredients(), submitted.instructions(), submitted.region(),
        submitted.dietaryTags(), "PENDING", 0, 0
      );
      service.submit(recipe);
      recordActivity(authorId, "shared recipe " + recipe.title());
      res.setStatus(HttpServletResponse.SC_CREATED);
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("message", "Recipe submitted for review"));
    } catch (JsonProcessingException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain a valid recipe");
    } catch (ValidationException e) {
      writeError(res, 422, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to save recipe", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to submit your recipe");
    }
  }

  @Override
  protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
    Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
    if (!(id instanceof Long authorId)) {
      writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "Please log in to edit your recipe");
      return;
    }
    try {
      long recipeId = recipeId(req);
      Recipe submitted = json.readValue(req.getReader(), Recipe.class);
      if (submitted == null) {
        writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain a recipe");
        return;
      }
      Recipe recipe = new Recipe(
        recipeId, authorId, null, submitted.title(), submitted.description(), submitted.category(),
        submitted.prepMinutes(), submitted.cookMinutes(), submitted.difficulty(), submitted.imageUrl(),
        null, submitted.ingredients(), submitted.instructions(), submitted.region(), submitted.dietaryTags(),
        "PENDING", 0, 0
      );
      service.validate(recipe);
      dao.updateOwned(recipeId, authorId, recipe);
      recordActivity(authorId, "updated recipe " + recipe.title());
      res.setContentType("application/json");
      json.writeValue(res.getWriter(), Map.of("message", "Recipe updated and submitted for review"));
    } catch (JsonProcessingException e) {
      writeError(res, HttpServletResponse.SC_BAD_REQUEST, "Request must contain a valid recipe");
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    } catch (ValidationException e) {
      writeError(res, 422, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to update recipe", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to update your recipe");
    }
  }

  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
    Object id = req.getSession(false) == null ? null : req.getSession(false).getAttribute("userId");
    if (!(id instanceof Long authorId)) {
      writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "Please log in to delete your recipe");
      return;
    }
    try {
      long recipeId = recipeId(req);
      dao.deleteOwned(recipeId, authorId);
      recordActivity(authorId, "deleted recipe " + recipeId);
      res.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (IllegalArgumentException e) {
      writeError(res, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    } catch (SQLException e) {
      getServletContext().log("Unable to delete recipe", e);
      writeError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to delete your recipe");
    }
  }

  private long recipeId(HttpServletRequest req) {
    String path = req.getPathInfo();
    if (path == null || !path.matches("/\\d+")) {
      throw new IllegalArgumentException("Choose a valid recipe");
    }
    long id = Long.parseLong(path.substring(1));
    if (id < 1) throw new IllegalArgumentException("Choose a valid recipe");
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
