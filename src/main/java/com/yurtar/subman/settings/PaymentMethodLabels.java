package com.yurtar.subman.settings;

import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.PaymentMethodType;

// Texts for showing payment methods. They're here and not in the model,
// because the model has to stay the same as the API DTO.
public class PaymentMethodLabels {

  public static String typeName(PaymentMethodType type) {
    return switch (type) {
      case CREDIT_CARD -> "Credit card";
      case DEBIT_CARD -> "Debit card";
      case PAYPAL -> "PayPal";
      case BANK_TRANSFER -> "Bank transfer";
      case CASH_ON_DELIVERY -> "Cash on delivery";
    };
  }

  // "Visa •••• 4242", or just the label if there's no card number
  public static String title(PaymentMethod method) {
    if (method.lastFourDigits() == null || method.lastFourDigits().isBlank()) {
      return method.label();
    }
    return method.label() + " •••• " + method.lastFourDigits();
  }
}
