package com.yurtar.subman.settings;

// Checks for account fields, used by the change forms and by creating an account.
// Each returns what's wrong, or null if it's fine.
public class AccountRules {

  public static final int MIN_PASSWORD_LENGTH = 8;

  public static String checkUsername(String username) {
    if (!username.matches("[A-Za-z0-9_.]{3,20}")) {
      return "Username: 3-20 letters, digits, _ or .";
    }
    return null;
  }

  public static String checkEmail(String email) {
    if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
      return "Enter a valid email, like you@example.com";
    }
    return null;
  }

  public static String checkNewPassword(String password, String repeat) {
    if (password.length() < MIN_PASSWORD_LENGTH) {
      return "Password needs at least " + MIN_PASSWORD_LENGTH + " characters";
    }
    if (!password.equals(repeat)) {
      return "Passwords don't match";
    }
    return null;
  }
}
