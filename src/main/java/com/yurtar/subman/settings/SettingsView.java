package com.yurtar.subman.settings;

import com.yurtar.subman.model.Account;
import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.SampleData;
import com.yurtar.subman.settings.CredentialForm.Credential;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Settings / account page. Left: account header + groups of settings,
// right: panel where the clicked setting gets edited (on the phone it was a separate screen).
public class SettingsView extends HBox {

  private Account account = SampleData.account();
  private final List<PaymentMethod> payments = new ArrayList<>(SampleData.paymentMethods());

  private final Label summary = new Label();
  private final Map<Credential, SettingsRow> credentialRows = new EnumMap<>(Credential.class);
  private final SettingsGroup paymentGroup = new SettingsGroup("PAYMENT METHODS", 68);
  // rows in the same order as payments
  private final List<SettingsRow> paymentRows = new ArrayList<>();
  private final VBox details = new VBox(12);
  private SettingsRow selectedRow;

  public SettingsView() {
    super(20);
    getStylesheets().add(getClass().getResource("/settings.css").toExternalForm());
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm()); // for the Save/Cancel buttons
    getStyleClass().add("settings-page");

    Label title = new Label("Account");
    title.getStyleClass().add("settings-title");
    summary.getStyleClass().add("settings-summary");

    SettingsGroup profile = new SettingsGroup("PROFILE", 60);
    for (Credential c : Credential.values()) {
      SettingsRow row = new SettingsRow(SettingsRow.iconTile(c.getIcon()), c.getTitle());
      row.setOnMouseClicked(e -> editCredential(row, c));
      credentialRows.put(c, row);
      profile.addRow(row);
    }

    VBox content = new VBox(24, new VBox(2, title, summary), profile, paymentGroup);
    content.getStyleClass().add("settings-content");

    ScrollPane left = new ScrollPane(content);
    left.setFitToWidth(true);
    left.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    left.getStyleClass().addAll("settings-scroll", "settings-left");
    HBox.setHgrow(left, Priority.ALWAYS);

    details.getStyleClass().add("settings-details");
    HBox.setHgrow(details, Priority.ALWAYS);
    // Esc closes whatever is open in the right panel
    setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.ESCAPE) showDetails(null, null);
    });

    getChildren().addAll(left, details);
    refresh();
    refreshPayments();
    showDetails(null, null);
  }

  // texts that show the current account
  private void refresh() {
    summary.setText(account.username() + " · " + account.email());
    credentialRows.get(Credential.USERNAME).setValue(account.username());
  }

  // rebuilds the payment rows from payments, + the "Add payment method" row at the end
  private void refreshPayments() {
    paymentGroup.clear();
    paymentRows.clear();
    for (int i = 0; i < payments.size(); i++) {
      PaymentMethod method = payments.get(i);
      int index = i;
      SettingsRow row = new SettingsRow(new CardTile(method.type()), PaymentMethodLabels.title(method));
      row.getStyleClass().add("settings-row-payment");
      String typeName = PaymentMethodLabels.typeName(method.type());
      // "PayPal / PayPal" looks silly, show the type only if the label is something else
      row.setSubtitle(typeName.equalsIgnoreCase(method.label()) ? null : typeName);
      row.setOnMouseClicked(e -> showPayment(index));
      paymentRows.add(row);
      paymentGroup.addRow(row);
    }

    // doesn't do anything yet, the form comes next
    SettingsRow add = new SettingsRow(CardTile.addTile(), "Add payment method");
    add.getStyleClass().addAll("settings-row-payment", "settings-row-add");
    add.setChevronVisible(false);
    paymentGroup.addRow(add);
  }

  // right panel: info about one payment method with a remove button
  private void showPayment(int index) {
    PaymentMethod method = payments.get(index);
    String typeName = PaymentMethodLabels.typeName(method.type());

    Label subtitle = new Label(typeName);
    subtitle.getStyleClass().add("settings-summary");
    HBox header = new HBox(14, new CardTile(method.type()),
            new VBox(2, panelTitle(PaymentMethodLabels.title(method)), subtitle));
    header.setAlignment(Pos.CENTER_LEFT);

    VBox info = new VBox(8,
            section("DETAILS"),
            row("Label", infoValue(method.label())),
            row("Type", infoValue(typeName))
    );
    if (method.lastFourDigits() != null) {
      info.getChildren().add(row("Card number", infoValue("•••• •••• •••• " + method.lastFourDigits())));
    }

    ScrollPane scroll = new ScrollPane(info);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("settings-scroll");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    Button remove = new Button("Remove");
    remove.getStyleClass().add("danger-button");
    remove.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(remove, Priority.ALWAYS);
    remove.setOnAction(e -> removePayment(index));

    showDetails(paymentRows.get(index), new VBox(16, header, scroll, new HBox(10, remove)));
  }

  private void removePayment(int index) {
    PaymentMethod removed = payments.remove(index);
    refreshPayments();
    showDone(PaymentMethodLabels.title(removed) + " removed");
  }

  private void editCredential(SettingsRow row, Credential credential) {
    CredentialForm form = new CredentialForm(credential, account);

    Button cancel = new Button("Cancel");
    cancel.getStyleClass().add("secondary-button");
    cancel.setOnAction(e -> showDetails(null, null));
    Button save = new Button("Save");
    save.getStyleClass().add("primary-button");
    save.setDefaultButton(true);
    save.setOnAction(e -> {
      Account updated = form.getResult();
      if (updated == null) return; // form shows what's wrong
      account = updated;
      refresh();
      showDone(credential.getTitle().replace("Change ", "") + " changed");
    });
    for (Button b : List.of(cancel, save)) {
      b.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(b, Priority.ALWAYS);
    }

    ScrollPane scroll = new ScrollPane(form);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("settings-scroll");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    showDetails(row, new VBox(12, panelTitle(credential.getTitle()), scroll, new HBox(10, cancel, save)));
    form.focusFirstField();
  }

  // highlights the row and puts content in the right panel, nulls = nothing selected
  private void showDetails(SettingsRow row, VBox content) {
    if (selectedRow != null) selectedRow.setSelected(false);
    selectedRow = row;
    if (row != null) row.setSelected(true);

    if (content == null) {
      Label hint = new Label("Select a setting to change it");
      hint.getStyleClass().add("settings-details-hint");
      details.getChildren().setAll(hint);
      return;
    }
    VBox.setVgrow(content, Priority.ALWAYS);
    details.getChildren().setAll(content);
  }

  // short confirmation after saving
  private void showDone(String message) {
    FontIcon check = new FontIcon("mdi2c-check-circle-outline");
    check.getStyleClass().add("settings-done-icon");
    Label text = new Label(message.substring(0, 1).toUpperCase() + message.substring(1));
    text.getStyleClass().add("settings-done-text");
    VBox done = new VBox(10, check, text);
    done.setAlignment(Pos.CENTER);
    showDetails(null, done);
  }

  private static Label infoValue(String text) {
    Label l = new Label(text);
    l.getStyleClass().add("settings-info-value");
    return l;
  }

  private static Label panelTitle(String text) {
    Label l = new Label(text);
    l.getStyleClass().add("settings-panel-title");
    return l;
  }
}
