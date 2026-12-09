package com.yurtar.subman.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class Database {
  private static Properties props;

  public static Connection getConnection() throws SQLException {
    Properties props = props();
    return DriverManager.getConnection(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password"));
  }

  // read once, on the first connection. A missing file gives a clear error instead of a NullPointerException
  private static Properties props() throws SQLException {
    if (props != null) return props;
    try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
      if (in == null) {
        throw new SQLException("db.properties not found, create it from db.properties.example");
      }
      Properties loaded = new Properties();
      loaded.load(in);
      props = loaded;
      return props;
    } catch (IOException e) {
      throw new SQLException("Can't read db.properties", e);
    }
  }

  // creates the tables from schema.sql if they don't exist yet
  public static void createTables() throws SQLException {
    String sql;
    try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
      sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new RuntimeException("Can't read schema.sql", e);
    }
    // drop "--" comments, then run the statements one by one
    sql = sql.replaceAll("--[^\n]*", "");
    try (Connection c = getConnection(); Statement st = c.createStatement()) {
      for (String statement : sql.split(";")) {
        if (!statement.isBlank()) {
          st.execute(statement);
        }
      }
    }
  }
}
