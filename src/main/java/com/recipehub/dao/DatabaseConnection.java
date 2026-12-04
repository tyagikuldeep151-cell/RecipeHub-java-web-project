package com.recipehub.dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipehub.service.PasswordHasher;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DatabaseConnection {
  private static final String URL = "jdbc:h2:" + databasePath() + ";MODE=PostgreSQL";
  private static final HikariDataSource DATA_SOURCE = DatabaseConfiguration.createDataSource(URL);
  private static final SecureRandom RANDOM = new SecureRandom();
  private static final Set<String> REGIONAL_CATALOG_TITLES = Set.of(
    "Gongura Pappu", "Arunachal Thukpa", "Khapse", "Assamese Masor Tenga",
    "Litti Chokha", "Thekua", "Goan Fish Curry", "Bebinca", "Haryanvi Meethe Chawal",
    "Himachali Siddu", "Jharkhand Dhuska", "Bisi Bele Bath", "Mysore Pak",
    "Dal Bafla", "Manipuri Eromba", "Chak-hao Kheer", "Meghalaya Jadoh",
    "Mizoram Sawhchiar", "Naga Smoked Pork with Bamboo Shoot", "Odisha Dalma",
    "Chhena Poda", "Rajasthani Dal Baati Churma", "Rajasthani Gatte Ki Sabzi",
    "Sikkimese Momo", "Sikkimese Sel Roti", "Awadhi Galouti Kebab",
    "Banarasi Tamatar Chaat", "Uttarakhand Bal Mithai", "Chandigarh Chole Bhature",
    "Amritsari Kulcha", "Dadra Nagar Haveli Ubadiyu", "Delhi Daulat Ki Chaat",
    "Delhi Papdi Chaat", "Kashmiri Rogan Josh", "Ladakhi Skyu",
    "Puducherry Kuzhi Paniyaram", "Himachali Chana Madra", "Jharkhand Chilka Roti",
    "Chhattisgarhi Ropa Bhaji", "Punjabi Malai Kofta", "Kerala Puttu",
    "Hyderabadi Haleem", "Punjabi Dal Makhani", "Butter Chicken"
  );
  private static final List<SeedRecipe> RECIPES = List.of(
    new SeedRecipe("Kanda Poha", "A quick, fluffy Maharashtra breakfast with curry leaves, peanuts and a bright squeeze of lime.", "Breakfast", 10, 10, "Easy", "photo-1601050690597-df0568f70950", "2 cups thick poha\n1 onion, finely chopped\n1/2 tsp mustard seeds\n8 curry leaves\n2 tbsp roasted peanuts\n1/4 tsp turmeric\n1 tbsp oil\nLime, coriander and salt", "Rinse poha briefly, drain and rest for five minutes. Heat oil; crackle mustard seeds, then add curry leaves, onion and turmeric. Stir in poha, peanuts and salt until hot. Finish with coriander and lime.", "Maharashtra", "Vegetarian,Vegan,Gluten-free"),
    new SeedRecipe("Masala Dosa with Sambar", "Crisp fermented rice-and-lentil crepes filled with spiced potato and served with warming sambar.", "Breakfast", 25, 25, "Intermediate", "photo-1589302168068-964664d93dc0", "4 cups fermented dosa batter\n3 potatoes, boiled and mashed\n1 onion, sliced\n1 tsp mustard seeds\n8 curry leaves\n1/2 tsp turmeric\n2 tbsp oil\nSambar and coconut chutney to serve", "Temper mustard seeds and curry leaves in oil. Add onion and turmeric; cook until soft. Fold in potatoes and salt. Spread a thin circle of batter on a hot oiled tawa, cook until crisp, add potato masala and fold. Serve with sambar and coconut chutney.", "Tamil Nadu", "Vegetarian,Gluten-free"),
    new SeedRecipe("Andhra Pesarattu", "A protein-rich green gram dosa with ginger, green chilli and a traditional upma filling.", "Breakfast", 15, 15, "Easy", "photo-1547592180-85f173990554", "1 cup whole green moong\n1 inch ginger\n2 green chillies\n1/2 tsp cumin\n1 onion, finely chopped\n2 tbsp rice flour\nOil and salt\nGinger chutney to serve", "Soak moong overnight. Blend with ginger, chillies, cumin, rice flour, salt and enough water for a pourable batter. Spread thinly on a hot tawa, sprinkle onion, drizzle with oil and cook both sides until crisp. Serve with ginger chutney.", "Andhra Pradesh", "Vegetarian,Vegan,Gluten-free"),
    new SeedRecipe("Gujarati Methi Thepla", "Soft fenugreek flatbreads with yoghurt and everyday spices, made for breakfast or travel.", "Breakfast", 20, 15, "Easy", "photo-1601050690597-df0568f70950", "2 cups whole-wheat atta\n1 cup chopped fresh methi\n2 tbsp yoghurt\n1 tsp sesame seeds\n1/2 tsp turmeric\n1 tsp chilli powder\n1 tbsp oil\nWater and salt", "Mix atta, methi, yoghurt, sesame, spices, oil and salt. Add water gradually to make a soft dough. Rest for ten minutes, divide into balls, roll thin and cook on a hot tawa with a little oil until golden spots appear.", "Gujarat", "Vegetarian"),
    new SeedRecipe("Punjabi Chole Masala", "Slow-simmered chickpeas in a tangy, dark Punjabi masala, finished with ginger and fresh coriander.", "Dinner", 15, 45, "Easy", "photo-1565557623262-b51c2513a641", "2 cups dried chickpeas, soaked overnight\n2 onions, chopped\n2 tomatoes, pureed\n1 tbsp ginger-garlic paste\n2 tbsp chole masala\n1 tsp cumin\n2 tbsp oil\nGinger, coriander and lemon", "Pressure-cook soaked chickpeas until tender. Brown cumin and onions in oil. Add ginger-garlic, tomato and chole masala; cook until glossy. Add chickpeas and their cooking liquid, simmer for twenty minutes and finish with ginger, coriander and lemon.", "Punjab", "Vegetarian,Vegan,Gluten-free"),
    new SeedRecipe("Hyderabadi Chicken Dum Biryani", "Aromatic basmati, saffron and marinated chicken cooked together on dum for a celebratory meal.", "Dinner", 30, 65, "Advanced", "photo-1563379091339-03246963d96c", "750 g chicken on the bone\n3 cups aged basmati rice\n1 cup yoghurt\n2 onions, thinly sliced\n2 tbsp biryani masala\n1 tsp ginger-garlic paste\nSaffron soaked in warm milk\nMint, coriander, ghee and salt", "Marinate chicken with yoghurt, ginger-garlic, biryani masala and salt for at least an hour. Parboil soaked rice with whole spices. Brown onions. Layer marinated chicken, rice, herbs, onions and saffron milk in a heavy pot. Seal and cook on low heat until chicken is tender and rice is fragrant.", "Telangana", "Contains dairy"),
    new SeedRecipe("Kerala Vegetable Stew with Appam", "A gently spiced coconut-milk stew with vegetables, curry leaves and soft lacy appams.", "Dinner", 20, 30, "Intermediate", "photo-1547592180-85f173990554", "2 cups mixed potato, carrot and green beans\n1 onion, sliced\n1 cup thin coconut milk\n1/2 cup thick coconut milk\n1 inch ginger, julienned\n1 green chilli\n8 curry leaves\n1 tsp coconut oil", "Simmer vegetables with onion, ginger, chilli, curry leaves and thin coconut milk until just tender. Stir in thick coconut milk and salt; warm gently without boiling. Temper extra curry leaves in coconut oil and pour over. Serve with appam.", "Kerala", "Vegetarian,Vegan,Gluten-free"),
    new SeedRecipe("Bengali Shorshe Maach", "Bengali fish cooked in a pungent mustard and green-chilli gravy with steamed rice.", "Dinner", 15, 20, "Intermediate", "photo-1519708227418-c8fd9a32b7a2", "500 g rohu or katla steaks\n3 tbsp yellow and black mustard seeds\n2 green chillies\n1/2 tsp nigella seeds\n1/2 tsp turmeric\n3 tbsp mustard oil\nSalt and steamed rice", "Soak mustard seeds for fifteen minutes and grind with a green chilli and water. Rub fish with turmeric and salt. Heat mustard oil until smoking; lightly fry the fish. Temper nigella seeds, add mustard paste and a splash of water, then simmer the fish gently until cooked.", "West Bengal", "Gluten-free"),
    new SeedRecipe("Bengali Mishti Doi", "Silky caramelised yoghurt, slow-set until delicately sweet and tangy.", "Dessert", 15, 0, "Easy", "photo-1488477181946-6428a0291777", "1 litre full-fat milk\n150 g jaggery or sugar\n3 tbsp plain yoghurt with live cultures\n4 earthen cups", "Reduce milk over low heat until slightly thick. Melt jaggery separately and stir into warm milk. Cool until just warm, whisk in yoghurt, pour into cups and cover. Leave somewhere warm for six to eight hours until set, then chill.", "West Bengal", "Vegetarian,Gluten-free"),
    new SeedRecipe("Gajar Ka Halwa", "Winter carrots slow-cooked with milk, ghee, cardamom, cashews and plump raisins.", "Dessert", 20, 55, "Intermediate", "photo-1606313564200-e75d5e30476c", "1 kg red carrots, grated\n1 litre full-fat milk\n4 tbsp ghee\n120 g sugar\n1/2 tsp cardamom\n2 tbsp chopped cashews\n2 tbsp raisins", "Cook grated carrots and milk in a heavy pan, stirring until most liquid evaporates. Add ghee and sugar; cook until glossy. Stir in cardamom, cashews and raisins. Serve warm.", "North India", "Vegetarian,Gluten-free"),
    new SeedRecipe("Semiya Payasam", "South Indian vermicelli kheer gently scented with cardamom and toasted cashews.", "Dessert", 10, 25, "Easy", "photo-1488477181946-6428a0291777", "1/2 cup semiya vermicelli\n1 litre milk\n1/3 cup sugar\n2 tbsp ghee\n10 cashews\n1 tbsp raisins\n1/4 tsp cardamom", "Fry vermicelli in a spoon of ghee until golden. Bring milk to a simmer; add vermicelli and cook until soft. Stir in sugar and cardamom. Fry cashews and raisins in remaining ghee and spoon over.", "Tamil Nadu", "Vegetarian"),
    new SeedRecipe("Maharashtrian Puran Poli", "Festive soft flatbread filled with chana dal, jaggery and cardamom, served with ghee.", "Dessert", 35, 35, "Advanced", "photo-1606313564200-e75d5e30476c", "1 cup chana dal\n1 cup jaggery, grated\n1 cup whole-wheat flour\n1/2 cup plain flour\n1/2 tsp cardamom\n1/4 tsp nutmeg\nGhee and water", "Cook chana dal until soft and drain thoroughly. Mash with jaggery, cardamom and nutmeg in a pan until thick; cool. Knead both flours with water and a little oil into a soft dough. Wrap a portion of filling in dough, roll gently and cook on a tawa with ghee.", "Maharashtra", "Vegetarian"),
    new SeedRecipe("Mumbai Pav Bhaji", "Street-style mashed vegetable bhaji, finished with butter, lime and coriander, with toasted pav.", "Vegetarian", 20, 35, "Easy", "photo-1606491956689-2ea866880c84", "3 potatoes, boiled\n1 cup cauliflower florets\n1/2 cup peas\n1 capsicum, chopped\n3 tomatoes, chopped\n2 tbsp pav bhaji masala\n2 tbsp butter\n8 pav rolls\nLime, onion and coriander", "Boil potatoes, cauliflower and peas until tender and mash. Fry capsicum and tomatoes in butter until soft. Add pav bhaji masala and mashed vegetables with a little water. Mash together on the pan and simmer until thick. Serve with butter-toasted pav, onion, lime and coriander.", "Maharashtra", "Vegetarian"),
    new SeedRecipe("Gujarati Khaman Dhokla", "Fluffy steamed chickpea-flour cakes with a mustard, curry-leaf and green-chilli tempering.", "Vegetarian", 15, 20, "Easy", "photo-1601050690597-df0568f70950", "1 cup besan\n1 tbsp semolina\n1 tbsp lemon juice\n1 tsp Eno fruit salt\n1 tsp sugar\n1 tsp mustard seeds\n8 curry leaves\n2 green chillies\nFresh coriander", "Whisk besan, semolina, lemon, sugar, salt and water into a smooth batter. Fold in Eno just before pouring into a greased tin. Steam for fifteen minutes. Temper mustard seeds, curry leaves and chillies in oil; pour over the cut dhokla and garnish with coriander.", "Gujarat", "Vegetarian"),
    new SeedRecipe("Punjabi Palak Paneer", "Soft paneer folded through a bright spinach gravy with ginger, garlic and warming garam masala.", "Vegetarian", 20, 25, "Intermediate", "photo-1565557623262-b51c2513a641", "400 g paneer, cubed\n500 g fresh spinach\n1 onion, chopped\n2 tomatoes, chopped\n1 tbsp ginger-garlic paste\n1/2 tsp cumin\n1/2 tsp garam masala\n2 tbsp cream or cashew cream", "Blanch spinach for two minutes, cool and blend. Brown cumin and onion in oil; add ginger-garlic and tomatoes and cook until soft. Stir in spinach and simmer. Add paneer, garam masala and salt; simmer for five minutes and finish with cream.", "Punjab", "Vegetarian,Gluten-free"),
    new SeedRecipe("Kashmiri Dum Aloo", "Baby potatoes simmered in a fragrant yoghurt gravy scented with fennel, ginger and Kashmiri chilli.", "Vegetarian", 20, 35, "Intermediate", "photo-1565557623262-b51c2513a641", "500 g baby potatoes\n1 cup plain yoghurt, whisked\n1 tsp fennel powder\n1 tsp Kashmiri chilli powder\n1/2 tsp dry ginger powder\n1/4 tsp asafoetida\n1/2 tsp garam masala\nMustard oil and salt", "Parboil baby potatoes, prick them and pan-fry until golden. Whisk yoghurt with fennel, chilli and ginger powders. Warm mustard oil, add asafoetida, lower the heat and stir in the yoghurt mixture. Add potatoes and a little water; cover and simmer until the gravy coats the potatoes.", "Kashmir", "Vegetarian,Gluten-free")
  );

  static {
    try {
      Class.forName("org.h2.Driver");
      init();
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private DatabaseConnection() {}

  private static String databasePath() {
    String configuredPath = System.getProperty("recipehub.db");
    return configuredPath == null || configuredPath.isBlank()
      ? "./data/recipehub"
      : configuredPath;
  }

  public static Connection open() throws SQLException {
    return DATA_SOURCE.getConnection();
  }

  public static void shutdown() throws SQLException {
    try {
      DATA_SOURCE.close();
    } finally {
      deregisterApplicationDrivers();
    }
  }

  private static void deregisterApplicationDrivers() throws SQLException {
    var drivers = DriverManager.getDrivers();
    while (drivers.hasMoreElements()) {
      Driver driver = drivers.nextElement();
      if (driver.getClass().getClassLoader() == DatabaseConnection.class.getClassLoader()) {
        DriverManager.deregisterDriver(driver);
      }
    }
  }

  private static String setting(String property, String environment, String fallback) {
    String value = System.getProperty(property);
    if (value == null || value.isBlank()) value = System.getenv(environment);
    return value == null ? fallback : value;
  }

  private static void init() throws Exception {
    try (Connection connection = open()) {
      DatabaseSchemaInitializer.initialize(connection);
      LegacyCredentialMigration.migrate(connection);
      seed(connection);
    }
  }

  private static void seed(Connection connection) throws SQLException, IOException {
    long demoUserId = ensureUser(connection, "RecipeHub Kitchen", "catalog@recipehub.invalid", "USER",
      "Sharing a curated collection of recipes.", randomPassword());
    bootstrapAdmin(connection);

    try (PreparedStatement removeLegacySeed = connection.prepareStatement(
        "DELETE FROM recipes WHERE author_id=? AND title='Golden Garlic Butter Pasta'")) {
      removeLegacySeed.setLong(1, demoUserId);
      removeLegacySeed.executeUpdate();
    }

    List<SeedRecipe> allRegionalRecipes = readRegionalRecipes();
    List<SeedRecipe> catalog = new ArrayList<>(RECIPES);
    catalog.addAll(allRegionalRecipes.stream()
      .filter(recipe -> REGIONAL_CATALOG_TITLES.contains(recipe.title())).toList());
    catalog.addAll(readInternationalRecipes());
    Map<String, DishImage> images = readDishImages();
    Set<String> currentTitles = catalog.stream().map(SeedRecipe::title).collect(java.util.stream.Collectors.toSet());
    List<SeedRecipe> previouslySeeded = new ArrayList<>(RECIPES);
    previouslySeeded.addAll(allRegionalRecipes);
    try (PreparedStatement hideRetired = connection.prepareStatement(
        "UPDATE recipes SET status='REJECTED' WHERE author_id=? AND title=? " +
        "AND status='APPROVED' AND (image_source_url IS NOT NULL OR image_url IS NULL)")) {
      for (SeedRecipe oldRecipe : previouslySeeded) {
        if (!currentTitles.contains(oldRecipe.title())) {
          hideRetired.setLong(1, demoUserId);
          hideRetired.setString(2, oldRecipe.title());
          hideRetired.addBatch();
        }
      }
      hideRetired.executeBatch();
    }
    String existsSql = "SELECT id FROM recipes WHERE author_id=? AND title=?";
    String updateSql = """
      UPDATE recipes SET title=?,description=?,category=?,prep_minutes=?,cook_minutes=?,difficulty=?,
        image_url=?,image_source_url=?,ingredients=?,instructions=?,region=?,dietary_tags=?,status='APPROVED'
      WHERE author_id=? AND title=?
      """;
    String insertSql = """
      INSERT INTO recipes(author_id,title,description,category,prep_minutes,cook_minutes,difficulty,
        image_url,image_source_url,ingredients,instructions,region,dietary_tags,status)
      VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)
      """;
    try (PreparedStatement exists = connection.prepareStatement(existsSql);
         PreparedStatement update = connection.prepareStatement(updateSql);
         PreparedStatement insert = connection.prepareStatement(insertSql)) {
      for (SeedRecipe recipe : catalog) {
        DishImage image = images.get(recipe.title());
        if (image == null || image.imageUrl().isBlank() || image.imageSource().isBlank()) {
          throw new SQLException("The Wikimedia image entry is incomplete for " + recipe.title());
        }
        String imageUrl = image.imageUrl();
        String imageSource = image.imageSource();
        String region = canonicalRegion(recipe.region());
        exists.setLong(1, demoUserId);
        exists.setString(2, recipe.title());
        try (ResultSet result = exists.executeQuery()) {
          if (result.next()) {
            update.setString(1, recipe.title());
            update.setString(2, recipe.description());
            update.setString(3, recipe.category());
            update.setInt(4, recipe.prepMinutes());
            update.setInt(5, recipe.cookMinutes());
            update.setString(6, recipe.difficulty());
            update.setString(7, imageUrl);
            update.setString(8, imageSource);
            update.setString(9, recipe.ingredients());
            update.setString(10, recipe.instructions());
            update.setString(11, region);
            update.setString(12, recipe.dietaryTags());
            update.setLong(13, demoUserId);
            update.setString(14, recipe.title());
            update.executeUpdate();
            continue;
          }
        }
        insert.setLong(1, demoUserId);
        insert.setString(2, recipe.title());
        insert.setString(3, recipe.description());
        insert.setString(4, recipe.category());
        insert.setInt(5, recipe.prepMinutes());
        insert.setInt(6, recipe.cookMinutes());
        insert.setString(7, recipe.difficulty());
        insert.setString(8, imageUrl);
        insert.setString(9, imageSource);
        insert.setString(10, recipe.ingredients());
        insert.setString(11, recipe.instructions());
        insert.setString(12, region);
        insert.setString(13, recipe.dietaryTags());
        insert.setString(14, "APPROVED");
        insert.executeUpdate();
      }
    }
  }

  private static List<SeedRecipe> readRegionalRecipes() throws IOException {
    try (InputStream input = DatabaseConnection.class.getResourceAsStream("/regional-recipes.json")) {
      if (input == null) throw new IOException("Regional recipe catalog was not found");
      return new ObjectMapper().readValue(input, new TypeReference<List<SeedRecipe>>() {});
    }
  }

  private static List<SeedRecipe> readInternationalRecipes() throws IOException {
    try (InputStream input = DatabaseConnection.class.getResourceAsStream("/international-recipes.json")) {
      if (input == null) throw new IOException("International recipe catalog was not found");
      return new ObjectMapper().readValue(input, new TypeReference<List<SeedRecipe>>() {});
    }
  }

  private static Map<String, DishImage> readDishImages() throws IOException {
    try (InputStream input = DatabaseConnection.class.getResourceAsStream("/dish-images.json")) {
      if (input == null) throw new IOException("Dish image catalog was not found");
      return new ObjectMapper().readValue(input, new TypeReference<HashMap<String, DishImage>>() {});
    }
  }

  private static String canonicalRegion(String region) {
    return switch (region) {
      case "Kashmir" -> "Jammu and Kashmir";
      case "North India" -> "Uttar Pradesh";
      default -> region;
    };
  }

  private static long ensureUser(
      Connection connection, String name, String email, String role, String bio, String password)
      throws SQLException {
    try (PreparedStatement select = connection.prepareStatement("SELECT id FROM users WHERE email=?")) {
      select.setString(1, email);
      try (ResultSet result = select.executeQuery()) {
        if (result.next()) {
          return result.getLong(1);
        }
      }
    }
    try (PreparedStatement insert = connection.prepareStatement(
        "INSERT INTO users(name,email,password_hash,role,bio) VALUES(?,?,?,?,?)",
        Statement.RETURN_GENERATED_KEYS)) {
      insert.setString(1, name);
      insert.setString(2, email);
      insert.setString(3, PasswordHasher.hash(password));
      insert.setString(4, role);
      insert.setString(5, bio);
      insert.executeUpdate();
      try (ResultSet keys = insert.getGeneratedKeys()) {
        if (keys.next()) {
          return keys.getLong(1);
        }
      }
    }
    throw new SQLException("Could not create the RecipeHub catalog owner account");
  }

  private static void bootstrapAdmin(Connection connection) throws SQLException {
    String password = setting("recipehub.admin.password", "RECIPEHUB_ADMIN_PASSWORD", null);
    if (password == null || password.isBlank()
        || Boolean.getBoolean("recipehub.admin.bootstrap.disabled")) return;
    if (password.length() < 16 || password.length() > 128) {
      throw new IllegalStateException("RECIPEHUB_ADMIN_PASSWORD must be between 16 and 128 characters.");
    }
    if (LegacyCredentialMigration.settingExists(connection, "admin_password_initialized")) return;

    ensureUser(connection, "RecipeHub Administrator", "admin@recipehub.dev", "ADMIN",
      "RecipeHub platform administrator.", password);
    try (PreparedStatement update = connection.prepareStatement(
        "UPDATE users SET password_hash=?,role='ADMIN' WHERE LOWER(email)='admin@recipehub.dev'")) {
      update.setString(1, PasswordHasher.hash(password));
      update.executeUpdate();
    }
    LegacyCredentialMigration.setSetting(connection, "admin_password_initialized", "complete");
  }

  private static String randomPassword() {
    byte[] bytes = new byte[32];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private record DishImage(String imageUrl, String imageSource) {}

  private record SeedRecipe(
    String title, String description, String category, int prepMinutes, int cookMinutes,
    String difficulty, String imageId, String ingredients, String instructions, String region,
    String dietaryTags
  ) {}
}
