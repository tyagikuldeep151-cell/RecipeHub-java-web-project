package com.recipehub.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

final class DatabaseConfiguration {
  private DatabaseConfiguration() {}

  static HikariDataSource createDataSource(String jdbcUrl) {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(jdbcUrl);
    config.setDriverClassName("org.h2.Driver");
    config.setUsername(setting("recipehub.db.user", "RECIPEHUB_DB_USER", "sa"));
    config.setPassword(setting("recipehub.db.password", "RECIPEHUB_DB_PASSWORD", ""));
    config.setPoolName("RecipeHub-H2");
    config.setMaximumPoolSize(Integer.getInteger("recipehub.db.poolSize", 10));
    config.setMinimumIdle(1);
    config.setConnectionTimeout(10_000);
    return new HikariDataSource(config);
  }

  private static String setting(String property, String environment, String fallback) {
    String value = System.getProperty(property);
    if (value == null || value.isBlank()) value = System.getenv(environment);
    return value == null ? fallback : value;
  }
}
