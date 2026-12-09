package com.yurtar.subman.subs;

import com.yurtar.subman.common.PaymentMethodLabels;
import com.yurtar.subman.common.components.CardTile;
import com.yurtar.subman.model.BillingCycle;
import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.Subscription;
import javafx.collections.ObservableList;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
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
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

// Fields for one subscription. Used by the details panel (edit) and the add dialog.
// Works like the API (SubscriptionRequest / UpdateSubscriptionRequest):
// - title 3-100 chars, plan empty or 3-50 chars, price >= 0 with max 2 decimals, payment method required
// - next payment date = start date + one cycle for a new sub, after that it can't be changed
// - a plan can be changed but not removed (PATCH ignores an empty plan)
public class SubscriptionForm extends VBox {

  private static final int TITLE_MIN = 3;
  private static final int TITLE_MAX = 100;
  private static final int PLAN_MIN = 3;
  private static final int PLAN_MAX = 50;
  // the database column is numeric(10, 2)
  private static final BigDecimal PRICE_MAX = new BigDecimal("99999999.99");

  private final TextField name = new TextField();
  private final TextField plan = new TextField();
  private final ToggleButton monthly = new ToggleButton("Monthly");
  private final ToggleButton yearly = new ToggleButton("Yearly");
  private final TextField price = new TextField();
  private final ComboBox<PaymentMethod> paymentMethod = new ComboBox<>();
  private final DatePicker startDate = new DatePicker();
  private final HBox startDateRow = row("Start date", startDate);
  private final Label nextPayment = new Label();
  private final Label dateHint = new Label();
  private final ColorPicker color = new ColorPicker();
  private final CheckBox pinned = new CheckBox("Pin on home page");
  private final Label error = new Label();
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
  // sub being edited (its id and date are kept), null = new sub
  private Subscription original;

  // paymentMethods: what can be picked in the payment method dropdown
  public SubscriptionForm(ObservableList<PaymentMethod> paymentMethods) {
    super(8);
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().add("sub-form");

    name.setPromptText("e.g. Netflix");
    plan.setPromptText("optional, e.g. Premium");
    price.setPromptText("0.00");

    // same list, not a copy, so it follows changes made in settings
    paymentMethod.setItems(paymentMethods);
    paymentMethod.setCellFactory(list -> new PaymentMethodCell(null));
    // a custom button cell hides the prompt text, so the cell shows it itself
    paymentMethod.setButtonCell(new PaymentMethodCell("Pick one"));
    paymentMethod.getStyleClass().add("payment-method-picker");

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
            row("Plan", plan),
            cycleToggle,
            section("PRICE"),
            row("Amount ($)", price),
            section("PAYMENT INFO"),
            row("Pay with", paymentMethod),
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
      plan.clear();
      price.clear();
      // first method as default, so a new sub can be added quickly
      paymentMethod.setValue(paymentMethod.getItems().isEmpty() ? null : paymentMethod.getItems().get(0));
      monthly.setSelected(true);
      startDate.setValue(LocalDate.now());
      color.setValue(Color.web("#abd1c6"));
      pinned.setSelected(false);
      showStartDate(true);
      updateNextPayment();
      return;
    }
    name.setText(sub.title());
    plan.setText(sub.plan() == null ? "" : sub.plan());
    // null if the method isn't on the list anymore, then the user has to pick another one
    paymentMethod.setValue(paymentMethod.getItems().stream()
            .filter(m -> m.id().equals(sub.paymentMethodId()))
            .findFirst().orElse(null));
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
    String t = name.getText().trim();
    if (t.length() < TITLE_MIN || t.length() > TITLE_MAX) {
      return fail("Name must have " + TITLE_MIN + "-" + TITLE_MAX + " characters");
    }

    String pl = plan.getText().trim();
    if (pl.isEmpty() && original != null && original.plan() != null) {
      return fail("The plan can be changed, but not removed");
    }
    if (!pl.isEmpty() && (pl.length() < PLAN_MIN || pl.length() > PLAN_MAX)) {
      return fail("Plan must have " + PLAN_MIN + "-" + PLAN_MAX + " characters or be empty");
    }

    BigDecimal p;
    try {
      p = new BigDecimal(price.getText().trim().replace(',', '.'));
    } catch (NumberFormatException e) {
      return fail("Price must be a number, like 9.99");
    }
    if (p.signum() < 0) {
      return fail("Price can't be negative");
    }
    if (p.stripTrailingZeros().scale() > 2) {
      return fail("Price can have at most 2 decimal places");
    }
    if (p.compareTo(PRICE_MAX) > 0) {
      return fail("Price is too big");
    }

    if (paymentMethod.getValue() == null) {
      return fail(paymentMethod.getItems().isEmpty()
              ? "Add a payment method in Settings first"
              : "Pick a payment method");
    }
    if (original == null && startDate.getValue() == null) {
      return fail("Pick the start date");
    }
    showError(null);

    UUID id = original == null ? UUID.randomUUID() : original.id(); // the API gives the real id
    // date is only set when adding, editing keeps it even if the cycle changed (the API does the same)
    LocalDate next = original == null ? nextAfter(startDate.getValue(), selectedCycle()) : original.nextBillingDate();
    return new Subscription(id, t, pl.isEmpty() ? null : pl, p.setScale(2), selectedCycle(), next,
            paymentMethod.getValue().id(), toHex(color.getValue()), pinned.isSelected());
  }

  private Subscription fail(String message) {
    showError(message);
    return null;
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

  // payment method in the dropdown: type tile + "Visa •••• 4242"
  private static class PaymentMethodCell extends ListCell<PaymentMethod> {
    private final String placeholder;

    PaymentMethodCell(String placeholder) {
      this.placeholder = placeholder;
    }

    @Override
    protected void updateItem(PaymentMethod method, boolean empty) {
      super.updateItem(method, empty);
      if (empty || method == null) {
        setText(placeholder);
        setGraphic(null);
        return;
      }
      setText(PaymentMethodLabels.title(method));
      setGraphic(new CardTile(method.type()));
    }
  }

  private static String toHex(Color c) {
    return String.format("#%02x%02x%02x",
            Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
  }
}
