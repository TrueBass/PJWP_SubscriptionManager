package com.yurtar.subman.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.UUID;

// Data shared by all pages while the app runs, so a change on one page shows up on the others.
// For now it starts with SampleData, later it will be loaded from / saved to the local database.
public class AppData {

  private static final ObservableList<PaymentMethod> paymentMethods =
          FXCollections.observableArrayList(SampleData.paymentMethods());
  private static final ObservableList<Subscription> subscriptions =
          FXCollections.observableArrayList(SampleData.subscriptions());

  public static ObservableList<PaymentMethod> paymentMethods() {
    return paymentMethods;
  }

  public static ObservableList<Subscription> subscriptions() {
    return subscriptions;
  }

  // subscriptions paid with this method. The API doesn't let you remove a method
  // while it's used (PaymentMethodService.removePaymentMethod -> ResourceInUseException)
  public static List<Subscription> subscriptionsPaidWith(UUID paymentMethodId) {
    return subscriptions.stream()
            .filter(s -> s.paymentMethodId().equals(paymentMethodId))
            .toList();
  }
}
