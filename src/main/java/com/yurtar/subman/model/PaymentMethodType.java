package com.yurtar.subman.model;

// Same values as PaymentMethodType in the API, the names have to match for JSON.
public enum PaymentMethodType {
  CREDIT_CARD,
  DEBIT_CARD,
  PAYPAL,
  BANK_TRANSFER,
  CASH_ON_DELIVERY
}
