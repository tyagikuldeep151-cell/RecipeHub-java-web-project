package com.recipehub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ActivityDAO {
  public void record(long actorId, String action) throws SQLException {
    try (Connection connection = DatabaseConnection.open();
         PreparedStatement statement = connection.prepareStatement(
           "INSERT INTO activity_log(actor_id,action) VALUES(?,?)")) {
      statement.setLong(1, actorId);
      statement.setString(2, action);
      statement.executeUpdate();
    }
  }
}
