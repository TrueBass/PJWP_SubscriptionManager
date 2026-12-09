package com.yurtar.subman.settings;

import com.yurtar.subman.model.Account;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

// Sign up form: username, email and password twice. Same rules as changing them later (AccountRules).
public class CreateAccountForm extends VBox {

  private final TextField username = new TextField();
  private final TextField email = new TextField();
  private final PasswordField password = new PasswordField();
  private final PasswordField repeatPassword = new PasswordField();
  private final Label error = new Label();

  public CreateAccountForm() {
    super(8);
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().addAll("sub-form", "settings-form");

    username.setPromptText("your_name");
    email.setPromptText("you@example.com");
    password.setPromptText("min. " + AccountRules.MIN_PASSWORD_LENGTH + " characters");

    error.getStyleClass().add("form-error");
    error.setWrapText(true);
    showError(null);

    getChildren().addAll(
            section("ACCOUNT"),
            row("Username", username),
            row("Email", email),
            section("PASSWORD"),
            row("Password", password),
            row("Repeat", repeatPassword),
            error
    );
  }

  public void focusFirstField() {
    username.requestFocus();
  }

  // the new account, or null and shows an error if something's wrong.
  // The password isn't kept anywhere yet, it will go to the API when signing up works for real
  public Account getAccount() {
    String name = username.getText().trim();
    String mail = email.getText().trim();
    String problem = AccountRules.checkUsername(name);
    if (problem == null) problem = AccountRules.checkEmail(mail);
    if (problem == null) problem = AccountRules.checkNewPassword(password.getText(), repeatPassword.getText());
    if (problem != null) {
      showError(problem);
      return null;
    }
    showError(null);
    return new Account(name, mail);
  }

  private void showError(String text) {
    error.setText(text == null ? "" : text);
    error.setVisible(text != null);
    error.setManaged(text != null);
  }
}
