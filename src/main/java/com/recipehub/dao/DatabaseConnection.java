package com.recipehub.dao;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
  private static final String URL = "jdbc:h2:" + databasePath() + ";MODE=PostgreSQL";
  private static final HikariDataSource DATA_SOURCE = DatabaseConfiguration.createDataSource(URL);

  static {
    try {
      Class.forName("org.h2.Driver");
      initializeDatabase();
    } catch (Exception exception) {
      throw new ExceptionInInitializerError(exception);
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

  private static void initializeDatabase() throws Exception {
    try (Connection connection = open()) {
      DatabaseSchemaInitializer.initialize(connection);
      LegacyCredentialMigration.migrate(connection);
      RecipeCatalogSeeder.seed(connection);
    }
  }
}
