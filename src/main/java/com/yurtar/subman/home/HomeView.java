package com.yurtar.subman.home;

import com.yurtar.subman.common.Spending;
import com.yurtar.subman.common.components.MainCard;
import com.yurtar.subman.common.components.SubscriptionList;
import com.yurtar.subman.model.AppData;
import com.yurtar.subman.model.Subscription;
import javafx.collections.ListChangeListener;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;

public class HomeView extends HBox {

    private final MainCard spendingCard = new MainCard();
    private final SubscriptionList upcoming = new SubscriptionList("Upcoming payments");
    private final SubscriptionList pinned = new SubscriptionList("Pinned");

    public HomeView() {
        super(20);
        getStylesheets().add(getClass().getResource("/home.css").toExternalForm());
        getStyleClass().add("root");

        VBox.setVgrow(pinned, Priority.ALWAYS);
        pinned.setEmptyText("There are no pinned subs yet");
        refresh();
        // subs added / edited / deleted on the subscriptions page show up here too (lists and card)
        AppData.subscriptions().addListener((ListChangeListener<Subscription>) change -> refresh());

        // Left: spending card with pinned list below. Right: upcoming payments.
        VBox left = new VBox(20, spendingCard, pinned);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(upcoming, Priority.ALWAYS);

        getChildren().addAll(left, upcoming);
    }

    private void refresh() {
        List<Subscription> subs = AppData.subscriptions();
        spendingCard.setMonthlySpent(Spending.monthlyTotal(subs));
        spendingCard.setActiveSubs(subs.size());
        spendingCard.setAnnualExpenses(Spending.yearlyTotal(subs));

        upcoming.setSubscriptions(AppData.subscriptions().stream()
                .sorted(Comparator.comparing(Subscription::nextBillingDate))
                .toList());
        pinned.setSubscriptions(AppData.subscriptions().stream().filter(Subscription::pinned).toList());
    }
}
