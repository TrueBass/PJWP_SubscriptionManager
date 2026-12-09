package com.yurtar.subman.subs;

import com.yurtar.subman.model.BillingCycle;
import com.yurtar.subman.model.SampleData;
import com.yurtar.subman.model.Subscription;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

// Fields for one subscription. Used by the details panel (edit) and the add dialog.
// Next payment date works like in the API: a new sub gets it from the start date + one cycle,
// after that it can't be changed (PATCH /subs/{id} has no date).
public class SubscriptionForm extends VBox {

  private final TextField name = new TextField();
  private final ToggleButton monthly = new ToggleButton("Monthly");
  private final ToggleButton yearly = new ToggleButton("Yearly");
  private final TextField price = new TextField();
  private final DatePicker startDate = new DatePicker();
  private final HBox startDateRow = row("Start date", startDate);
  private final Label nextPayment = new Label();
  private final Label dateHint = new Label();
  private final ColorPicker color = new ColorPicker();
  private final CheckBox pinned = new CheckBox("Pin on home page");
  private final Label error = new Label();
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
  // sub being edited, its fields that aren't in the form (id, plan, payment method) are kept. null = new sub
  private Subscription original;

  public SubscriptionForm() {
    super(8);
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().add("sub-form");

    name.setPromptText("e.g. Netflix");
    price.setPromptText("0.00");

    ToggleGroup cycle = new ToggleGroup();
    monthly.setToggleGroup(cycle);
    yearly.setToggleGroup(cycle);
    monthly.setMaxWidth(Double.MAX_VALUE);
    yearly.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(monthly, Priority.ALWAYS);
    HBox.setHgrow(yearly, Priority.ALWAYS);
    // the next payment of a new sub moves with the start date and the cycle
    cycle.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> updateNextPayment());
    startDate.valueProperty().addListener((obs, oldDate, newDate) -> updateNextPayment());
    nextPayment.getStyleClass().add("form-row-value");
    dateHint.getStyleClass().add("form-hint");
    dateHint.setWrapText(true);
    // wraps to the form width instead of making the panel wider
    dateHint.setPrefWidth(0);
    dateHint.setMaxWidth(Double.MAX_VALUE);

    HBox cycleToggle = new HBox(4, monthly, yearly);
    cycleToggle.getStyleClass().add("cycle-toggle");

    error.getStyleClass().add("form-error");
    error.setManaged(false);

    getChildren().addAll(
            section("PLAN DETAILS"),
            row("Name", name),
            cycleToggle,
            section("PRICE"),
            row("Amount ($)", price),
            section("PAYMENT INFO"),
            startDateRow,
            row("Next payment", nextPayment),
            dateHint,
            section("OTHER"),
            row("Color", color),
            row(null, pinned),
            error
    );
    setSubscription(null);
  }

  // fills the fields, null = empty form for a new sub
  public void setSubscription(Subscription sub) {
    showError(null);
    original = sub;
    if (sub == null) {
      name.clear();
      price.clear();
      monthly.setSelected(true);
      startDate.setValue(LocalDate.now());
      color.setValue(Color.web("#abd1c6"));
      pinned.setSelected(false);
      showStartDate(true);
      updateNextPayment();
      return;
    }
    name.setText(sub.title());
    price.setText(sub.price().toPlainString());
    yearly.setSelected(sub.billingCycle() == BillingCycle.YEARLY);
    monthly.setSelected(!yearly.isSelected());
    showStartDate(false);
    nextPayment.setText(sub.nextBillingDate().format(DATE));
    color.setValue(Color.web(sub.color()));
    pinned.setSelected(sub.pinned());
  }

  // builds a sub from the fields, or returns null and shows an error if something's wrong
  public Subscription getSubscription() {
    String n = name.getText().trim();
    if (n.isEmpty()) {
      showError("Name can't be empty");
      return null;
    }
    BigDecimal p;
    try {
      p = new BigDecimal(price.getText().trim().replace(',', '.'));
    } catch (NumberFormatException e) {
      showError("Price must be a number, like 9.99");
      return null;
    }
    if (p.signum() < 0) {
      showError("Price can't be negative");
      return null;
    }
    if (original == null && startDate.getValue() == null) {
      showError("Pick the start date");
      return null;
    }
    showError(null);
    // TODO next step: plan field and payment method picker, for now new subs use the first method
    UUID id = original == null ? UUID.randomUUID() : original.id();
    String plan = original == null ? null : original.plan();
    UUID paymentMethodId = original == null ? SampleData.paymentMethods().get(0).id() : original.paymentMethodId();
    // date is only set when adding, editing keeps it even if the cycle changed (the API does the same)
    LocalDate next = original == null ? nextAfter(startDate.getValue(), selectedCycle()) : original.nextBillingDate();
    return new Subscription(id, n, plan, p, selectedCycle(), next, paymentMethodId,
            toHex(color.getValue()), pinned.isSelected());
  }

  // new sub: start date picker + calculated next payment, existing sub: next payment only, read-only
  private void showStartDate(boolean show) {
    startDateRow.setVisible(show);
    startDateRow.setManaged(show);
    dateHint.setText(show
            ? "First payment is one billing cycle after the start date."
            : "The payment date can't be changed after the subscription was added.");
  }

  private void updateNextPayment() {
    if (original != null) return; // existing subs keep their date
    LocalDate start = startDate.getValue();
    nextPayment.setText(start == null ? "-" : nextAfter(start, selectedCycle()).format(DATE));
  }

  private BillingCycle selectedCycle() {
    return yearly.isSelected() ? BillingCycle.YEARLY : BillingCycle.MONTHLY;
  }

  // same as SubsService.addSubscription in the API
  private static LocalDate nextAfter(LocalDate start, BillingCycle cycle) {
    return cycle == BillingCycle.YEARLY ? start.plusYears(1) : start.plusMonths(1);
  }

  private void showError(String text) {
    error.setText(text == null ? "" : text);
    error.setVisible(text != null);
    error.setManaged(text != null);
  }

  private static String toHex(Color c) {
    return String.format("#%02x%02x%02x",
            Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
  }
}
