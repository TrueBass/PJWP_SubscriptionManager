package com.yurtar.subman.settings;

import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

// Setting the app PIN: new PIN typed twice, only digits.
public class PinForm extends VBox {

  public static final int PIN_LENGTH = 4;

  private final PasswordField newPin = pinField();
  private final PasswordField repeatPin = pinField();
  private final Label error = new Label();

  public PinForm() {
    super(8);
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().addAll("sub-form", "settings-form");

    error.getStyleClass().add("form-error");
    showError(null);

    getChildren().addAll(
            section("NEW PIN"),
            row("PIN", newPin),
            row("Repeat", repeatPin),
            error
    );
  }

  public void focusFirstField() {
    newPin.requestFocus();
  }

  // the new PIN, or null and shows an error if something's wrong
  public String getNewPin() {
    if (newPin.getText().length() != PIN_LENGTH) {
      return fail("PIN must have " + PIN_LENGTH + " digits");
    }
    if (!newPin.getText().equals(repeatPin.getText())) {
      return fail("PINs don't match");
    }
    showError(null);
    return newPin.getText();
  }

  private String fail(String message) {
    showError(message);
    return null;
  }

  private void showError(String text) {
    error.setText(text == null ? "" : text);
    error.setVisible(text != null);
    error.setManaged(text != null);
  }

  // password field that only takes up to 4 digits
  private static PasswordField pinField() {
    PasswordField field = new PasswordField();
    field.setPromptText(PIN_LENGTH + " digits");
    field.setTextFormatter(new TextFormatter<String>(change ->
            change.getControlNewText().matches("\\d{0," + PIN_LENGTH + "}") ? change : null));
    return field;
  }
}
