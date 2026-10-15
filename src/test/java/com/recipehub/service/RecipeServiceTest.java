package com.recipehub.service;

import com.recipehub.dao.RecipeDAO;
import com.recipehub.model.Recipe;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RecipeServiceTest {
  @Test
  void rejectsMissingRecipeContent() {
    assertAll(
      () -> assertInvalid(recipe(null, "Description", "Ingredients", "Instructions", 10, 20), "A title is required"),
      () -> assertInvalid(recipe("Title", " ", "Ingredients", "Instructions", 10, 20), "A description is required"),
      () -> assertInvalid(recipe("Title", "Description", "", "Instructions", 10, 20), "Ingredients are required"),
      () -> assertInvalid(recipe("Title", "Description", "Ingredients", " ", 10, 20), "Instructions are required")
    );
  }

  @Test
  void rejectsNullRecipesAndNegativeCookingTimes() {
    assertThrows(ValidationException.class, () -> new RecipeService(new RecipeDAO()).submit(null));
    assertAll(
      () -> assertInvalid(recipe("Title", "Description", "Ingredients", "Instructions", -1, 20), "Cooking times must be between 0 and 1440 minutes"),
      () -> assertInvalid(recipe("Title", "Description", "Ingredients", "Instructions", 10, -1), "Cooking times must be between 0 and 1440 minutes")
    );
  }

  @Test
  void rejectsFieldsThatWouldExceedDatabaseConstraints() {
    assertAll(
      () -> assertInvalid(recipe("x".repeat(141), "Description", "Ingredients", "Instructions", 10, 20), "Recipe title cannot exceed 140 characters"),
      () -> assertInvalid(recipe("Title", "x".repeat(501), "Ingredients", "Instructions", 10, 20), "Recipe description cannot exceed 500 characters"),
      () -> assertInvalid(recipe("Title", "Description", "Ingredients", "Instructions", 10, 20, "Other"), "Choose a valid recipe category"),
      () -> assertInvalid(recipe("Title", "Description", "Ingredients", "Instructions", 10, 20, "Dinner", "Expert", "Vegetarian"), "Choose a valid recipe difficulty"),
      () -> assertInvalid(recipe("Title", "Description", "Ingredients", "Instructions", 10, 20, "Dinner", "Easy", "Carnivore"), "Choose valid dietary tags")
    );
  }

  @Test
  void persistsValidRecipe() throws Exception {
    RecordingRecipeDAO dao = new RecordingRecipeDAO();
    Recipe recipe = recipe("Title", "Description", "Ingredients", "Instructions", 10, 20);

    new RecipeService(dao).submit(recipe);

    assertSame(recipe, dao.saved);
  }

  @Test
  void acceptsRecipesWithoutDietaryTags() throws Exception {
    RecordingRecipeDAO dao = new RecordingRecipeDAO();
    Recipe recipe = recipe("Title", "Description", "Ingredients", "Instructions", 10, 20, "Dinner", "Easy", null);

    new RecipeService(dao).submit(recipe);

    assertSame(recipe, dao.saved);
  }

  private static void assertInvalid(Recipe recipe, String expectedMessage) {
    ValidationException error = assertThrows(
      ValidationException.class,
      () -> new RecipeService(new RecipeDAO()).submit(recipe)
    );
    org.junit.jupiter.api.Assertions.assertEquals(expectedMessage, error.getMessage());
  }

  private static Recipe recipe(String title, String description, String ingredients, String instructions, int prepMinutes, int cookMinutes) {
    return recipe(title, description, ingredients, instructions, prepMinutes, cookMinutes, "Dinner", "Easy", "Vegetarian");
  }

  private static Recipe recipe(String title, String description, String ingredients, String instructions, int prepMinutes, int cookMinutes, String category) {
    return recipe(title, description, ingredients, instructions, prepMinutes, cookMinutes, category, "Easy", "Vegetarian");
  }

  private static Recipe recipe(String title, String description, String ingredients, String instructions, int prepMinutes, int cookMinutes, String category, String difficulty, String dietaryTags) {
    return new Recipe(0, 1, "Test Cook", title, description, category, prepMinutes, cookMinutes, difficulty, "", null, ingredients, instructions, "Punjab", dietaryTags, "PENDING", 0, 0);
  }

  private static final class RecordingRecipeDAO extends RecipeDAO {
    private Recipe saved;

    @Override
    public void save(Recipe recipe) {
      saved = recipe;
    }
  }
}
