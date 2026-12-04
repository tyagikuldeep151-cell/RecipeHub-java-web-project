package com.recipehub.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

final class DatabaseSchemaInitializer {
  private DatabaseSchemaInitializer() {}

  static void initialize(Connection connection) throws SQLException, IOException {
    try (Statement statement = connection.createStatement();
         InputStream input = DatabaseSchemaInitializer.class.getResourceAsStream("/schema.sql")) {
      if (input == null) throw new IllegalStateException("Database schema resource was not found");
      for (String sql : new String(input.readAllBytes(), StandardCharsets.UTF_8).split(";")) {
        if (!sql.isBlank()) statement.execute(sql);
      }
    }
  }
}
