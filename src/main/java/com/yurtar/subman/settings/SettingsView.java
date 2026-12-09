package com.yurtar.subman.settings;

import com.yurtar.subman.common.components.CardTile;
import com.yurtar.subman.common.components.ToggleSwitch;
import com.yurtar.subman.common.PaymentMethodLabels;
import com.yurtar.subman.model.Account;
import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.AppData;
import com.yurtar.subman.model.AppSettings;
import com.yurtar.subman.model.Subscription;
import com.yurtar.subman.settings.CredentialForm.Credential;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Settings / account page. Left: account header + groups of settings,
// right: panel where the clicked setting gets edited (on the phone it was a separate screen).
public class SettingsView extends HBox {

  // null = not signed in. Saved on this computer (AppSettings), later it will come from logging in to the API
  private Account account = AppSettings.account();
  // from the local database, shared with the subscriptions page (payment method picker)
  private final List<PaymentMethod> payments = AppData.paymentMethods();

  private final Label summary = new Label();
  private final Map<Credential, SettingsRow> credentialRows = new EnumMap<>(Credential.class);
  private final SettingsGroup paymentGroup = new SettingsGroup("PAYMENT METHODS", 68);
  // rows in the same order as payments
  private final List<SettingsRow> paymentRows = new ArrayList<>();
  private final VBox details = new VBox(12);
  // UI only for now: the switch doesn't send anything anywhere yet, there's no API connection
  private final ToggleSwitch syncSwitch = new ToggleSwitch();
  private final SettingsRow syncRow = new SettingsRow(SettingsRow.iconTile("mdi2c-cloud-sync-outline"), "Sync with cloud");
  private final SettingsRow syncNowRow = new SettingsRow(SettingsRow.iconTile("mdi2s-sync"), "Sync now");
  private final SettingsGroup syncGroup = new SettingsGroup("SYNC", 60);
  private final SettingsGroup accountGroup = new SettingsGroup("CLOUD ACCOUNT", 60);
  private final SettingsRow createAccountRow =
          new SettingsRow(SettingsRow.iconTile("mdi2a-account-plus-outline"), "Create account");
  private final SettingsRow signOutRow = new SettingsRow(SettingsRow.iconTile("mdi2l-logout"), "Sign out");
  private final SettingsRow pinRow = new SettingsRow(SettingsRow.iconTile("mdi2d-dialpad"), "App PIN");
  private LocalTime lastSynced; // null = never
  private boolean syncing;
  private SettingsRow addPaymentRow;
  private SettingsRow selectedRow;

  public SettingsView() {
    super(20);
    getStylesheets().add(getClass().getResource("/settings.css").toExternalForm());
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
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

    syncRow.setTrailing(syncSwitch);
    // clicking anywhere on the row flips the switch, not only on the switch itself
    syncRow.setOnMouseClicked(e -> syncSwitch.setSelected(!syncSwitch.isSelected()));
    // stays on after restarting the app (set before the listener, so opening the app doesn't sync)
    syncSwitch.setSelected(account != null && AppSettings.isSyncOn());
    // turning it on syncs right away
    syncSwitch.selectedProperty().addListener((obs, wasOn, on) -> {
      try {
        AppSettings.setSyncOn(on);
      } catch (SQLException e) {
        syncRow.setSubtitle("Couldn't save it: " + e.getMessage());
        return;
      }
      if (on) syncNow();
      else refreshSync();
    });
    syncNowRow.setChevronVisible(false);
    syncNowRow.setOnMouseClicked(e -> syncNow());

    createAccountRow.setSubtitle("To sync your subscriptions between devices");
    createAccountRow.getStyleClass().add("settings-row-add");
    createAccountRow.setOnMouseClicked(e -> createAccount());
    signOutRow.getStyleClass().add("settings-row-danger");
    signOutRow.setOnMouseClicked(e -> confirmSignOut());

    SettingsGroup security = new SettingsGroup("SECURITY", 60);
    pinRow.setSubtitle("Ask for a PIN when the app opens");
    pinRow.setOnMouseClicked(e -> editPin());
    security.addRow(pinRow);

    VBox content = new VBox(24, new VBox(2, title, summary), accountGroup, profile, syncGroup, security, paymentGroup);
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
    refreshPin();
    refreshPayments();
    showDetails(null, null);
  }

  // texts that show the current account
  private void refresh() {
    boolean signedIn = account != null;
    summary.setText(signedIn
            ? account.username() + " · " + account.email()
            : "Not signed in · your data is kept on this computer");
    credentialRows.get(Credential.USERNAME).setValue(signedIn ? account.username() : null);
    // there's nothing to change without an account
    credentialRows.values().forEach(row -> row.setDisable(!signedIn));
    // no account = nothing to sync to
    if (!signedIn) syncSwitch.setSelected(false);
    refreshSync();

    // create account when signed out, sign out when signed in
    accountGroup.clear();
    if (signedIn) {
      signOutRow.setSubtitle("Signed in as " + account.username());
      accountGroup.addRow(signOutRow);
    } else {
      accountGroup.addRow(createAccountRow);
    }
  }

  // sync group: the switch row, + "Sync now" row while sync is on
  private void refreshPin() {
    pinRow.setValue(AppSettings.hasPin() ? "On" : "Off");
  }

  private void refreshSync() {
    boolean signedIn = account != null;
    syncRow.setDisable(!signedIn);
    if (!signedIn) {
      syncRow.setSubtitle("Create an account to turn it on");
    } else if (syncSwitch.isSelected()) {
      syncRow.setSubtitle("On · changes are sent to your account");
    } else {
      syncRow.setSubtitle("Off · changes stay on this computer");
    }

    if (syncing) {
      syncNowRow.setValue("Syncing...");
    } else if (lastSynced == null) {
      syncNowRow.setValue("Never synced");
    } else {
      syncNowRow.setValue("Last synced " + lastSynced.format(DateTimeFormatter.ofPattern("HH:mm")));
    }
    syncNowRow.setDisable(syncing);

    syncGroup.clear();
    syncGroup.addRow(syncRow);
    if (syncSwitch.isSelected()) syncGroup.addRow(syncNowRow);
  }

  // TODO send the changes to the API. For now it only pretends, so the UI can be tried out
  private void syncNow() {
    if (syncing) return;
    syncing = true;
    refreshSync();
    PauseTransition wait = new PauseTransition(Duration.seconds(1.5));
    wait.setOnFinished(e -> {
      syncing = false;
      lastSynced = LocalTime.now();
      refreshSync();
    });
    wait.play();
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
      row.setOnMouseClicked(e -> editPayment(index));
      paymentRows.add(row);
      paymentGroup.addRow(row);
    }

    addPaymentRow = new SettingsRow(CardTile.addTile(), "Add payment method");
    addPaymentRow.getStyleClass().addAll("settings-row-payment", "settings-row-add");
    addPaymentRow.setChevronVisible(false);
    addPaymentRow.setOnMouseClicked(e -> editPayment(-1));
    paymentGroup.addRow(addPaymentRow);
  }

  // right panel: form for one payment method, index -1 = adding a new one.
  // Like on the subscriptions page, clicking a method opens its edit form right away.
  private void editPayment(int index) {
    boolean isNew = index < 0;
    PaymentMethod method = isNew ? null : payments.get(index);

    PaymentMethodForm form = new PaymentMethodForm();
    form.setPaymentMethod(method);

    Node header;
    if (isNew) {
      header = panelTitle("New payment method");
    } else {
      Label subtitle = new Label(PaymentMethodLabels.typeName(method.type()));
      subtitle.getStyleClass().add("settings-summary");
      HBox box = new HBox(14, new CardTile(method.type()),
              new VBox(2, panelTitle(PaymentMethodLabels.title(method)), subtitle));
      box.setAlignment(Pos.CENTER_LEFT);
      header = box;
    }

    ScrollPane scroll = new ScrollPane(form);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("settings-scroll");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    // new: Cancel / Add, existing: Remove / Save
    Button left = new Button(isNew ? "Cancel" : "Remove");
    left.getStyleClass().add(isNew ? "secondary-button" : "danger-button");
    left.setOnAction(e -> {
      if (isNew) showDetails(null, null);
      else removePayment(index, form);
    });
    Button save = new Button(isNew ? "Add" : "Save");
    save.getStyleClass().add("primary-button");
    save.setDefaultButton(true);
    save.setOnAction(e -> savePayment(form, index));
    for (Button b : List.of(left, save)) {
      b.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(b, Priority.ALWAYS);
    }

    showDetails(isNew ? addPaymentRow : paymentRows.get(index),
            new VBox(16, header, scroll, new HBox(10, left, save)));
    if (isNew) form.focusLabel();
  }

  // index -1 = add as new
  private void savePayment(PaymentMethodForm form, int index) {
    PaymentMethod method = form.getPaymentMethod();
    if (method == null) return; // form shows what's wrong

    // the API doesn't allow two methods with the same label
    for (int i = 0; i < payments.size(); i++) {
      if (i != index && payments.get(i).label().equals(method.label())) {
        form.showError("You already have a payment method called \"" + method.label() + "\"");
        return;
      }
    }

    try {
      if (index < 0) {
        AppData.addPaymentMethod(method);
      } else {
        AppData.updatePaymentMethod(method);
      }
    } catch (SQLException e) {
      form.showError("Couldn't save it: " + e.getMessage());
      return;
    }
    refreshPayments();
    showDone(PaymentMethodLabels.title(method) + (index < 0 ? " added" : " saved"));
  }

  // like the API, a method can't be removed while some subscription is paid with it
  private void removePayment(int index, PaymentMethodForm form) {
    List<Subscription> usedBy = AppData.subscriptionsPaidWith(payments.get(index).id());
    if (!usedBy.isEmpty()) {
      String names = String.join(", ", usedBy.stream().map(Subscription::title).toList());
      form.showError("Can't remove it, it's used by: " + names + ". Pick another payment method for them first.");
      return;
    }
    PaymentMethod removed = payments.get(index);
    try {
      AppData.removePaymentMethod(removed);
    } catch (SQLException e) {
      form.showError("Couldn't remove it: " + e.getMessage());
      return;
    }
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
      try {
        AppSettings.setAccount(updated);
      } catch (SQLException ex) {
        form.showError("Couldn't save it: " + ex.getMessage());
        return;
      }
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

  // sign up in the right panel. UI only for now: the account isn't sent to the API yet
  private void createAccount() {
    CreateAccountForm form = new CreateAccountForm();

    Label info = new Label("Your subscriptions and payment methods on this computer stay as they are "
            + "and get synced to the new account when you turn on sync.");
    info.getStyleClass().add("settings-summary");
    info.setWrapText(true);

    Button cancel = new Button("Cancel");
    cancel.getStyleClass().add("secondary-button");
    cancel.setOnAction(e -> showDetails(null, null));
    Button create = new Button("Create account");
    create.getStyleClass().add("primary-button");
    create.setDefaultButton(true);
    create.setOnAction(e -> {
      Account created = form.getAccount();
      if (created == null) return; // form shows what's wrong
      try {
        AppSettings.setAccount(created);
      } catch (SQLException ex) {
        form.showError("Couldn't save it: " + ex.getMessage());
        return;
      }
      account = created;
      refresh();
      showDone("Account created, you can turn on sync now");
    });
    for (Button b : List.of(cancel, create)) {
      b.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(b, Priority.ALWAYS);
    }

    ScrollPane scroll = new ScrollPane(form);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("settings-scroll");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    showDetails(createAccountRow,
            new VBox(12, new VBox(6, panelTitle("Create account"), info), scroll, new HBox(10, cancel, create)));
    form.focusFirstField();
  }

  // set a PIN, or change / remove the one there is
  private void editPin() {
    boolean hasPin = AppSettings.hasPin();
    PinForm form = new PinForm(hasPin);

    Label info = new Label(hasPin
            ? "Type your current PIN to change it or to remove it."
            : "You'll need to type it every time you open Sub Man.");
    info.getStyleClass().add("settings-summary");
    info.setWrapText(true);

    // no PIN: Cancel / Set PIN, has PIN: Remove PIN / Save
    Button left = new Button(hasPin ? "Remove PIN" : "Cancel");
    left.getStyleClass().add(hasPin ? "danger-button" : "secondary-button");
    left.setOnAction(e -> {
      if (!hasPin) {
        showDetails(null, null);
      } else if (form.checkCurrentPin()) {
        try {
          AppSettings.setPin(null);
        } catch (SQLException ex) {
          form.showError("Couldn't save it: " + ex.getMessage());
          return;
        }
        refreshPin();
        showDone("PIN removed");
      }
    });
    Button save = new Button(hasPin ? "Save" : "Set PIN");
    save.getStyleClass().add("primary-button");
    save.setDefaultButton(true);
    save.setOnAction(e -> {
      String newPin = form.getNewPin();
      if (newPin == null) return; // form shows what's wrong
      try {
        AppSettings.setPin(newPin);
      } catch (SQLException ex) {
        form.showError("Couldn't save it: " + ex.getMessage());
        return;
      }
      refreshPin();
      showDone(hasPin ? "PIN changed" : "PIN set");
    });
    for (Button b : List.of(left, save)) {
      b.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(b, Priority.ALWAYS);
    }

    ScrollPane scroll = new ScrollPane(form);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("settings-scroll");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    showDetails(pinRow, new VBox(12, new VBox(6, panelTitle(hasPin ? "Change app PIN" : "Set app PIN"), info),
            scroll, new HBox(10, left, save)));
    form.focusFirstField();
  }

  // asks first, so a misclick doesn't turn sync off
  private void confirmSignOut() {
    Label info = new Label("Sync turns off. Your subscriptions and payment methods stay on this computer, "
            + "you can keep using the app without an account.");
    info.getStyleClass().add("settings-summary");
    info.setWrapText(true);
    Region space = new Region();
    VBox.setVgrow(space, Priority.ALWAYS);

    Button cancel = new Button("Cancel");
    cancel.getStyleClass().add("secondary-button");
    cancel.setOnAction(e -> showDetails(null, null));
    Button signOut = new Button("Sign out");
    signOut.getStyleClass().add("danger-button");
    signOut.setOnAction(e -> {
      try {
        AppSettings.setAccount(null);
      } catch (SQLException ex) {
        info.setText("Couldn't sign out: " + ex.getMessage());
        return;
      }
      account = null;
      refresh();
      showDone("Signed out");
    });
    for (Button b : List.of(cancel, signOut)) {
      b.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(b, Priority.ALWAYS);
    }

    showDetails(signOutRow, new VBox(12, panelTitle("Sign out?"), info, space, new HBox(10, cancel, signOut)));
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

  private static Label panelTitle(String text) {
    Label l = new Label(text);
    l.getStyleClass().add("settings-panel-title");
    return l;
  }
}
