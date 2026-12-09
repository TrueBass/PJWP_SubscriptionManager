package com.yurtar.subman.settings;

import com.yurtar.subman.common.PaymentMethodLabels;
import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.PaymentMethodType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.UUID;

import static com.yurtar.subman.common.components.FormRows.row;
import static com.yurtar.subman.common.components.FormRows.section;

// Fields for one payment method, used for adding a new one and editing.
// Checks the same rules as the API (UpdatePaymentMethodRequest): label 3-100 chars, last digits empty or 4 digits.
public class PaymentMethodForm extends VBox {

  private static final int LABEL_MIN = 3;
  private static final int LABEL_MAX = 100;

  private final TextField label = new TextField();
  private final ComboBox<PaymentMethodType> type = new ComboBox<>();
  private final TextField lastFourDigits = new TextField();
  private final VBox cardSection;
  private final Label error = new Label();
  private UUID id;

  public PaymentMethodForm() {
    super(8);
    getStylesheets().add(getClass().getResource("/form.css").toExternalForm());
    getStyleClass().addAll("sub-form", "settings-form"); // settings-form: boxed inputs, see form.css

    label.setPromptText("e.g. Visa, Main card");

    type.getItems().setAll(PaymentMethodType.values());
    type.setConverter(new StringConverter<>() {
      @Override
      public String toString(PaymentMethodType t) {
        return t == null ? "" : PaymentMethodLabels.typeName(t);
      }

      @Override
      public PaymentMethodType fromString(String s) {
        return null; // not editable, never called
      }
    });
    // card number only makes sense for cards
    type.valueProperty().addListener((obs, oldType, newType) -> updateCardSection());

    lastFourDigits.setPromptText("1234");
    // only digits, max 4 of them
    lastFourDigits.setTextFormatter(new TextFormatter<String>(change ->
            change.getControlNewText().matches("\\d{0,4}") ? change : null));

    cardSection = new VBox(8, section("CARD"), row("Last 4 digits", lastFourDigits));

    error.getStyleClass().add("form-error");
    error.setWrapText(true);

    getChildren().addAll(
            section("PAYMENT METHOD"),
            row("Label", label),
            row("Type", type),
            cardSection,
            error
    );
    setPaymentMethod(null);
  }

  // fills the fields, null = empty form for a new method
  public void setPaymentMethod(PaymentMethod method) {
    showError(null);
    if (method == null) {
      id = null;
      label.clear();
      type.setValue(PaymentMethodType.CREDIT_CARD);
      lastFourDigits.clear();
    } else {
      id = method.id();
      label.setText(method.label());
      type.setValue(method.type());
      lastFourDigits.setText(method.lastFourDigits() == null ? "" : method.lastFourDigits());
    }
    updateCardSection();
  }

  // builds a method from the fields, or returns null and shows an error if something's wrong.
  // New methods get a temporary id, the API will give the real one.
  public PaymentMethod getPaymentMethod() {
    String l = label.getText().trim();
    if (l.length() < LABEL_MIN || l.length() > LABEL_MAX) {
      showError("Label must have " + LABEL_MIN + "-" + LABEL_MAX + " characters");
      return null;
    }
    String digits = isCard(type.getValue()) ? lastFourDigits.getText() : "";
    if (!digits.isEmpty() && digits.length() != 4) {
      showError("Enter all 4 last digits or leave it empty");
      return null;
    }
    showError(null);
    return new PaymentMethod(id == null ? UUID.randomUUID() : id, l, type.getValue(),
            digits.isEmpty() ? null : digits);
  }

  public void showError(String text) {
    error.setText(text == null ? "" : text);
    error.setVisible(text != null);
    error.setManaged(text != null);
  }

  public void focusLabel() {
    label.requestFocus();
  }

  private void updateCardSection() {
    boolean card = isCard(type.getValue());
    cardSection.setVisible(card);
    cardSection.setManaged(card);
  }

  private static boolean isCard(PaymentMethodType t) {
    return t == PaymentMethodType.CREDIT_CARD || t == PaymentMethodType.DEBIT_CARD;
  }
}
