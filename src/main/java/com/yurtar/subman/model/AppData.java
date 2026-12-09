package com.yurtar.subman.model;

import com.yurtar.subman.db.Database;
import com.yurtar.subman.db.PaymentMethodRepository;
import com.yurtar.subman.db.SubscriptionRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

// Data shared by all pages, so a change on one page shows up on the others.
// Loaded from the local database on start. Every change is saved to the database first
// and only then shown in the lists, so the pages never show something that wasn't saved.
public class AppData {

  private static final PaymentMethodRepository paymentMethodRepo = new PaymentMethodRepository();
  private static final SubscriptionRepository subscriptionRepo = new SubscriptionRepository();

  private static final ObservableList<PaymentMethod> paymentMethods = FXCollections.observableArrayList();
  private static final ObservableList<Subscription> subscriptions = FXCollections.observableArrayList();
  // read-only views made once: a new wrapper on every call would drop listeners added to it
  // (it only keeps a weak link to the list, so it gets garbage collected with its listeners)
  private static final ObservableList<PaymentMethod> paymentMethodsReadOnly =
          FXCollections.unmodifiableObservableList(paymentMethods);
  private static final ObservableList<Subscription> subscriptionsReadOnly =
          FXCollections.unmodifiableObservableList(subscriptions);

  // called once on start, before the pages are created
  public static void load() throws SQLException {
    Database.createTables();
    paymentMethods.setAll(paymentMethodRepo.findAll());
    subscriptions.setAll(subscriptionRepo.findAll());
  }

  // read-only, change them with the methods below
  public static ObservableList<PaymentMethod> paymentMethods() {
    return paymentMethodsReadOnly;
  }

  public static ObservableList<Subscription> subscriptions() {
    return subscriptionsReadOnly;
  }

  // subscriptions paid with this method. The API doesn't let you remove a method
  // while it's used (PaymentMethodService.removePaymentMethod -> ResourceInUseException)
  public static List<Subscription> subscriptionsPaidWith(UUID paymentMethodId) {
    return subscriptions.stream()
            .filter(s -> s.paymentMethodId().equals(paymentMethodId))
            .toList();
  }

  public static void addPaymentMethod(PaymentMethod m) throws SQLException {
    paymentMethodRepo.insert(m);
    paymentMethods.add(m);
  }

  public static void updatePaymentMethod(PaymentMethod m) throws SQLException {
    paymentMethodRepo.update(m);
    paymentMethods.set(indexOf(paymentMethods, m.id()), m);
  }

  public static void removePaymentMethod(PaymentMethod m) throws SQLException {
    paymentMethodRepo.delete(m.id());
    paymentMethods.remove(indexOf(paymentMethods, m.id()));
  }

  public static void addSubscription(Subscription s) throws SQLException {
    subscriptionRepo.insert(s);
    subscriptions.add(s);
  }

  public static void updateSubscription(Subscription s) throws SQLException {
    subscriptionRepo.update(s);
    subscriptions.set(indexOf(subscriptions, s.id()), s);
  }

  public static void removeSubscription(Subscription s) throws SQLException {
    subscriptionRepo.delete(s.id());
    subscriptions.remove(indexOf(subscriptions, s.id()));
  }

  // position of the item with this id (records with changed fields aren't equal anymore, ids stay the same)
  private static int indexOf(List<?> list, UUID id) {
    for (int i = 0; i < list.size(); i++) {
      Object item = list.get(i);
      UUID itemId = item instanceof PaymentMethod m ? m.id() : ((Subscription) item).id();
      if (itemId.equals(id)) return i;
    }
    throw new IllegalArgumentException("No item with id " + id);
  }
}
