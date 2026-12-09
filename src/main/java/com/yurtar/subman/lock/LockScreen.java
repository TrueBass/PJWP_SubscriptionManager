package com.yurtar.subman.lock;

import com.yurtar.subman.model.AppSettings;
import com.yurtar.subman.settings.PinForm;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

// Full window "enter your PIN" screen, shown on start when a PIN is set.
// Covers the whole app (and hides it, so you can't Tab into it), goes away after the right PIN.
// Like the add subscription popup it needs the scene root to be a StackPane (see Main).
public class LockScreen extends StackPane {

  private final PasswordField pin = new PasswordField();
  private final Label error = new Label();
  private StackPane root;
  private Node app;

  public LockScreen() {
    getStylesheets().add(getClass().getResource("/lock.css").toExternalForm());
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm()); // Unlock button
    getStyleClass().add("lock-screen");

    FontIcon icon = new FontIcon("mdi2l-lock-outline");
    icon.getStyleClass().add("lock-icon");
    Label title = new Label("Sub Man is locked");
    title.getStyleClass().add("lock-title");
    Label hint = new Label("Enter your PIN");
    hint.getStyleClass().add("lock-hint");

    pin.getStyleClass().add("lock-pin");
    pin.setPromptText("••••");
    pin.setMaxWidth(160);
    // only digits, and it checks by itself when all 4 are typed
    pin.setTextFormatter(new TextFormatter<String>(change ->
            change.getControlNewText().matches("\\d{0," + PinForm.PIN_LENGTH + "}") ? change : null));
    pin.textProperty().addListener((obs, oldText, text) -> {
      if (text.length() == PinForm.PIN_LENGTH) tryUnlock();
    });
    pin.setOnAction(e -> tryUnlock());

    error.getStyleClass().add("lock-error");
    error.setVisible(false);

    Button unlock = new Button("Unlock");
    unlock.getStyleClass().add("primary-button");
    unlock.setPrefWidth(160);
    unlock.setOnAction(e -> tryUnlock());

    VBox box = new VBox(12, icon, title, hint, pin, error, unlock);
    box.setAlignment(Pos.CENTER);
    getChildren().add(box);
  }

  public void show(Scene scene) {
    root = (StackPane) scene.getRoot();
    app = root.getChildren().get(0);
    app.setVisible(false);
    root.getChildren().add(this);
    pin.requestFocus();
  }

  private void tryUnlock() {
    if (AppSettings.checkPin(pin.getText())) {
      root.getChildren().remove(this);
      app.setVisible(true);
    } else {
      error.setText("Wrong PIN, try again");
      error.setVisible(true);
      pin.clear();
    }
  }
}
