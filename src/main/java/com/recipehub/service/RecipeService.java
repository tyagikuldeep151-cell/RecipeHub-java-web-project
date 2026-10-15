package com.recipehub.service;

import com.recipehub.dao.RecipeDAO;
import com.recipehub.model.Recipe;
import java.sql.SQLException;
import java.util.Set;

/** Application service keeps request validation out of the servlet layer. */
public class RecipeService {
  private static final Set<String> CATEGORIES = Set.of("Breakfast", "Dinner", "Dessert", "Vegetarian");
  private static final Set<String> DIFFICULTIES = Set.of("Easy", "Intermediate", "Advanced");
  private static final Set<String> DIETARY_TAGS = Set.of("Vegetarian", "Vegan", "Gluten-free", "Contains dairy");

  private final RecipeDAO dao;

  public RecipeService(RecipeDAO dao) {
    this.dao = dao;
  }

  public void submit(Recipe recipe) throws ValidationException, SQLException {
    validate(recipe);
    dao.save(recipe);
  }

  public void validate(Recipe recipe) throws ValidationException {
    if (recipe == null || recipe.title() == null || recipe.title().isBlank()) {
      throw new ValidationException("A title is required");
    }
    if (recipe.title().length() > 140) {
      throw new ValidationException("Recipe title cannot exceed 140 characters");
    }
    if (recipe.description() == null || recipe.description().isBlank()) {
      throw new ValidationException("A description is required");
    }
    if (recipe.description().length() > 500) {
      throw new ValidationException("Recipe description cannot exceed 500 characters");
    }
    if (recipe.ingredients() == null || recipe.ingredients().isBlank()) {
      throw new ValidationException("Ingredients are required");
    }
    if (recipe.instructions() == null || recipe.instructions().isBlank()) {
      throw new ValidationException("Instructions are required");
    }
    if (recipe.prepMinutes() < 0 || recipe.cookMinutes() < 0
        || recipe.prepMinutes() > 1440 || recipe.cookMinutes() > 1440) {
      throw new ValidationException("Cooking times must be between 0 and 1440 minutes");
    }
    if (recipe.category() == null || !CATEGORIES.contains(recipe.category())) {
      throw new ValidationException("Choose a valid recipe category");
    }
    if (recipe.difficulty() == null || !DIFFICULTIES.contains(recipe.difficulty())) {
      throw new ValidationException("Choose a valid recipe difficulty");
    }
    if (recipe.region() == null || recipe.region().isBlank()) {
      throw new ValidationException("Recipe region is required");
    }
    if (recipe.region().length() > 60) {
      throw new ValidationException("Recipe region cannot exceed 60 characters");
    }
    if (recipe.imageUrl() != null && !recipe.imageUrl().isBlank()
        && (recipe.imageUrl().length() > 500 || !recipe.imageUrl().matches("(?i)^https://\\S+$"))) {
      throw new ValidationException("Recipe photo must use a valid HTTPS image URL");
    }
    if (recipe.dietaryTags() != null && !recipe.dietaryTags().isBlank()) {
      if (recipe.dietaryTags().length() > 240) {
        throw new ValidationException("Dietary tags cannot exceed 240 characters");
      }
      for (String tag : recipe.dietaryTags().split(",", -1)) {
        if (!DIETARY_TAGS.contains(tag.trim())) {
          throw new ValidationException("Choose valid dietary tags");
        }
      }
    }
  }
}
