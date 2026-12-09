package com.yurtar.subman.settings;

import com.yurtar.subman.model.Account;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

// Fields for changing one account credential: username, email or password.
public class CredentialForm extends VBox {

  public enum Credential {
    USERNAME("Change username", "mdi2a-at"),
    EMAIL("Change email", "mdi2e-email-outline"),
    PASSWORD("Change password", "mdi2l-lock-outline");

    private final String title;
    private final String icon;

    Credential(String title, String icon) {
      this.title = title;
      this.icon = icon;
    }

    public String getTitle() {
      return title;
    }

    public String getIcon() {
      return icon;
    }
  }

  private static final int MIN_PASSWORD_LENGTH = 8;

  private final Credential credential;
  private final Account account;
  private final TextField newValue = new TextField();
  private final PasswordField currentPassword = new PasswordField();
  private final PasswordField newPassword = new PasswordField();
  private final PasswordField repeatPassword = new PasswordField();
  private final Label error = new Label();

  public CredentialForm(Credential credential, Account account) {
    super(8);
    this.credential = credential;
    this.account = account;
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().addAll("sub-form", "settings-form"); // settings-form: boxed inputs, see form.css

    error.getStyleClass().add("form-error");
    showError(null);

    switch (credential) {
      case USERNAME -> {
        newValue.setPromptText("new_username");
        getChildren().addAll(
                section("USERNAME"),
                row("Current", currentValue(account.username())),
                row("New username", newValue)
        );
      }
      case EMAIL -> {
        newValue.setPromptText("you@example.com");
        currentPassword.setPromptText("required");
        getChildren().addAll(
                section("EMAIL"),
                row("Current", currentValue(account.email())),
                row("New email", newValue),
                section("CONFIRM IT'S YOU"),
                row("Password", currentPassword)
        );
      }
      case PASSWORD -> {
        newPassword.setPromptText("min. " + MIN_PASSWORD_LENGTH + " characters");
        getChildren().addAll(
                section("CURRENT PASSWORD"),
                row("Password", currentPassword),
                section("NEW PASSWORD"),
                row("New password", newPassword),
                row("Repeat", repeatPassword)
        );
      }
    }
    getChildren().add(error);
  }

  // so you can start typing right after clicking the row
  public void focusFirstField() {
    (credential == Credential.PASSWORD ? currentPassword : newValue).requestFocus();
  }

  // account with the new value, or null and shows an error if something's wrong.
  // Password change returns the same account, there's no password in it yet.
  public Account getResult() {
    return switch (credential) {
      case USERNAME -> changeUsername();
      case EMAIL -> changeEmail();
      case PASSWORD -> changePassword();
    };
  }

  private Account changeUsername() {
    String name = newValue.getText().trim();
    if (!name.matches("[A-Za-z0-9_.]{3,20}")) {
      return fail("Username: 3-20 letters, digits, _ or .");
    }
    if (name.equals(account.username())) {
      return fail("That's already your username");
    }
    showError(null);
    return new Account(name, account.email());
  }

  private Account changeEmail() {
    String email = newValue.getText().trim();
    if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
      return fail("Enter a valid email, like you@example.com");
    }
    if (email.equalsIgnoreCase(account.email())) {
      return fail("That's already your email");
    }
    if (currentPassword.getText().isEmpty()) {
      return fail("Enter your password to confirm");
    }
    showError(null);
    return new Account(account.username(), email);
  }

  private Account changePassword() {
    if (currentPassword.getText().isEmpty()) {
      return fail("Enter your current password");
    }
    if (newPassword.getText().length() < MIN_PASSWORD_LENGTH) {
      return fail("New password needs at least " + MIN_PASSWORD_LENGTH + " characters");
    }
    if (newPassword.getText().equals(currentPassword.getText())) {
      return fail("New password must be different");
    }
    if (!newPassword.getText().equals(repeatPassword.getText())) {
      return fail("Passwords don't match");
    }
    showError(null);
    return account;
  }

  private Account fail(String message) {
    showError(message);
    return null;
  }

  private void showError(String text) {
    error.setText(text == null ? "" : text);
    error.setVisible(text != null);
    error.setManaged(text != null);
  }

  private static Label currentValue(String text) {
    Label l = new Label(text);
    l.getStyleClass().add("form-row-label");
    return l;
  }
}
