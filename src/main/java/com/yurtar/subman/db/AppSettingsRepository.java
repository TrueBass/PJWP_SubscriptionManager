package com.yurtar.subman.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

// app_settings table in the local database, simple key -> value
public class AppSettingsRepository {

  public Map<String, String> findAll() throws SQLException {
    try (Connection c = Database.getConnection();
         PreparedStatement st = c.prepareStatement("SELECT key, value FROM app_settings");
         ResultSet rs = st.executeQuery()) {
      Map<String, String> settings = new HashMap<>();
      while (rs.next()) {
        settings.put(rs.getString("key"), rs.getString("value"));
      }
      return settings;
    }
  }

  // inserts or overwrites the setting, null value removes it
  public void put(String key, String value) throws SQLException {
    if (value == null) {
      remove(key);
      return;
    }
    String sql = "INSERT INTO app_settings (key, value) VALUES (?, ?) "
            + "ON CONFLICT (key) DO UPDATE SET value = EXCLUDED.value";
    try (Connection c = Database.getConnection(); PreparedStatement st = c.prepareStatement(sql)) {
      st.setString(1, key);
      st.setString(2, value);
      st.executeUpdate();
    }
  }

  public void remove(String key) throws SQLException {
    try (Connection c = Database.getConnection();
         PreparedStatement st = c.prepareStatement("DELETE FROM app_settings WHERE key = ?")) {
      st.setString(1, key);
      st.executeUpdate();
    }
  }
}
