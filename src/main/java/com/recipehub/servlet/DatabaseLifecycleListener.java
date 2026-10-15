package com.recipehub.servlet;

import com.recipehub.dao.DatabaseConnection;
import com.recipehub.service.ActivityLogService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.SQLException;

@WebListener
public final class DatabaseLifecycleListener implements ServletContextListener {
  @Override
  public void contextInitialized(ServletContextEvent event) {
    try (Connection ignored = DatabaseConnection.open()) {
      event.getServletContext().setAttribute(
        ActivityLogService.CONTEXT_ATTRIBUTE, new ActivityLogService());
      event.getServletContext().log("RecipeHub database initialized.");
    } catch (SQLException exception) {
      throw new IllegalStateException("RecipeHub database could not be initialized.", exception);
    }
  }

  @Override
  public void contextDestroyed(ServletContextEvent event) {
    Object service = event.getServletContext().getAttribute(ActivityLogService.CONTEXT_ATTRIBUTE);
    if (service instanceof ActivityLogService activityLogService) {
      activityLogService.close();
    }
    try {
      DatabaseConnection.shutdown();
    } catch (SQLException exception) {
      event.getServletContext().log("RecipeHub database could not be shut down cleanly.", exception);
    }
  }
}
