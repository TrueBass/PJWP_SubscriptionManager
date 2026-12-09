package com.yurtar.subman.model;

import com.yurtar.subman.db.AppSettingsRepository;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

// Settings of the app on this computer: signed in account, sync switch and app PIN.
// Loaded from the local database on start, every change is saved right away (like AppData).
public class AppSettings {

  private static final String USERNAME = "account.username";
  private static final String EMAIL = "account.email";
  private static final String SYNC_ON = "sync.on";
  private static final String PIN_HASH = "pin.hash";

  private static final AppSettingsRepository repo = new AppSettingsRepository();
  private static final Map<String, String> values = new HashMap<>();
  // so the sidebar can show the lock button only when there is a PIN
  private static final ReadOnlyBooleanWrapper pinSet = new ReadOnlyBooleanWrapper(false);

  // called once on start, after AppData.load() created the tables
  public static void load() throws SQLException {
    values.clear();
    values.putAll(repo.findAll());
    pinSet.set(hasPin());
  }

  // null = not signed in
  public static Account account() {
    String username = values.get(USERNAME);
    return username == null ? null : new Account(username, values.get(EMAIL));
  }

  // null = sign out
  public static void setAccount(Account account) throws SQLException {
    put(USERNAME, account == null ? null : account.username());
    put(EMAIL, account == null ? null : account.email());
  }

  public static boolean isSyncOn() {
    return Boolean.parseBoolean(values.get(SYNC_ON));
  }

  public static void setSyncOn(boolean on) throws SQLException {
    put(SYNC_ON, on ? "true" : null);
  }

  public static boolean hasPin() {
    return values.containsKey(PIN_HASH);
  }

  public static boolean checkPin(String pin) {
    return hasPin() && values.get(PIN_HASH).equals(hash(pin));
  }

  // null = remove the PIN
  public static void setPin(String pin) throws SQLException {
    put(PIN_HASH, pin == null ? null : hash(pin));
    pinSet.set(hasPin());
  }

  public static ReadOnlyBooleanProperty pinSetProperty() {
    return pinSet.getReadOnlyProperty();
  }

  private static void put(String key, String value) throws SQLException {
    repo.put(key, value);
    if (value == null) values.remove(key);
    else values.put(key, value);
  }

  // the PIN itself isn't stored, only its SHA-256, so it can't just be read from the database
  private static String hash(String pin) {
    try {
      byte[] bytes = MessageDigest.getInstance("SHA-256").digest(pin.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(bytes);
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException(e); // every Java has SHA-256
    }
  }
}
