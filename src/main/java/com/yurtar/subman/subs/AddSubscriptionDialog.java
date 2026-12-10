package com.yurtar.subman.subs;

import com.yurtar.subman.model.AppData;
import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.Subscription;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

// Popup with an empty SubscriptionForm, shown on top of the app in the same window, the app under it gets blurred.
// It used to be a separate window over the app, but then the app couldn't be moved and the popup
// didn't fit when the form got longer. Needs the scene root to be a StackPane (see Main).
public class AddSubscriptionDialog extends StackPane {

  private final SubscriptionForm form;
  private StackPane root;
  private Node app;

  public AddSubscriptionDialog(ObservableList<PaymentMethod> paymentMethods, Consumer<Subscription> onAdd) {
    getStylesheets().add(getClass().getResource("/subs.css").toExternalForm());
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().add("dialog-backdrop");

    Label title = new Label("New subscription");
    title.getStyleClass().add("dialog-title");

    form = new SubscriptionForm(paymentMethods);
    // the form scrolls when the window is too small, so the buttons are always visible
    ScrollPane scroll = new ScrollPane(form);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("subs-details-scroll");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    Button cancel = new Button("Cancel");
    cancel.getStyleClass().add("secondary-button");
    cancel.setOnAction(e -> close());
    Button add = new Button("Add");
    add.getStyleClass().add("primary-button");
    add.setDefaultButton(true);
    add.setOnAction(e -> {
      Subscription sub = form.getSubscription();
      if (sub == null) return; // form shows the error
      try {
        AppData.addSubscription(sub);
      } catch (SQLException ex) {
        form.showError("Couldn't save it: " + ex.getMessage());
        return; // keep the dialog open, nothing is lost
      }
      onAdd.accept(sub);
      close();
    });
    for (Button b : List.of(cancel, add)) {
      b.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(b, Priority.ALWAYS);
    }

    VBox card = new VBox(12, title, scroll, new HBox(10, cancel, add));
    card.getStyleClass().add("dialog-card");
    // not wider than 400, and not taller than it needs (or than the window, then the form scrolls)
    card.setMaxSize(400, Region.USE_PREF_SIZE);
    // clicks inside the card shouldn't close the dialog
    card.setOnMouseClicked(e -> e.consume());
    getChildren().add(card);

    // dark see-through layer over the whole app, click on it = cancel
    setOnMouseClicked(e -> close());
    setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.ESCAPE) close();
    });
  }

  public void show(Scene scene) {
    root = (StackPane) scene.getRoot();
    app = root.getChildren().get(0);
    app.setEffect(new GaussianBlur(12));
    root.getChildren().add(this);
    requestFocus(); // so Esc works right away
  }

  public void close() {
    root.getChildren().remove(this);
    app.setEffect(null);
  }
}
