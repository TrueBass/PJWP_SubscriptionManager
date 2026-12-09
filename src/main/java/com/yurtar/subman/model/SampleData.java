package com.yurtar.subman.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// Fake data for the UI until we load it from the database
public class SampleData {

  public static Account account() {
    return new Account("alex_m", "alex@example.com");
  }

  // fixed ids, so subscriptions can point to them with paymentMethodId
  private static final UUID VISA = UUID.fromString("6f1c2a0e-1b7d-4c55-9a3e-0c4b5d6e7f01");
  private static final UUID MASTERCARD = UUID.fromString("6f1c2a0e-1b7d-4c55-9a3e-0c4b5d6e7f02");
  private static final UUID PAYPAL = UUID.fromString("6f1c2a0e-1b7d-4c55-9a3e-0c4b5d6e7f03");

  public static List<PaymentMethod> paymentMethods() {
    return List.of(
            new PaymentMethod(VISA, "Visa", PaymentMethodType.CREDIT_CARD, "4242"),
            new PaymentMethod(MASTERCARD, "Mastercard", PaymentMethodType.DEBIT_CARD, "8812"),
            new PaymentMethod(PAYPAL, "PayPal", PaymentMethodType.PAYPAL, null)
    );
  }

  public static List<Subscription> subscriptions() {
    LocalDate today = LocalDate.now();
    return List.of(
            sub("Netflix", "Standard", "15.49", BillingCycle.MONTHLY, today.plusDays(1), VISA, "#e50914", false),
            sub("Spotify", "Premium Individual", "10.99", BillingCycle.MONTHLY, today.plusDays(3), PAYPAL, "#1db954", true),
            sub("iCloud+", "50 GB", "2.99", BillingCycle.MONTHLY, today.plusDays(8), VISA, "#3693f3", true),
            sub("ChatGPT", "Plus", "20.00", BillingCycle.MONTHLY, today.plusDays(11), MASTERCARD, "#10a37f", true),
            sub("Disney+", null, "13.99", BillingCycle.MONTHLY, today.plusDays(15), VISA, "#113ccf", false),
            sub("YouTube", "Premium", "13.99", BillingCycle.MONTHLY, today.plusDays(18), MASTERCARD, "#ff0000", false),
            sub("Duolingo", "Super", "83.99", BillingCycle.YEARLY, today.plusDays(22), PAYPAL, "#58cc02", false),
            sub("Strava", null, "11.99", BillingCycle.MONTHLY, today.plusDays(28), VISA, "#fc4c02", false)
    );
  }

  private static Subscription sub(String title, String plan, String price, BillingCycle cycle,
                                  LocalDate next, UUID paymentMethodId, String color, boolean pinned) {
    return new Subscription(UUID.randomUUID(), title, plan, new BigDecimal(price), cycle, next,
            paymentMethodId, color, pinned);
  }
}
