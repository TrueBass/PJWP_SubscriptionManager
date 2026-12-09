package com.yurtar.subman.home;

import com.yurtar.subman.common.components.MainCard;
import com.yurtar.subman.common.components.SubscriptionList;
import com.yurtar.subman.model.AppData;
import com.yurtar.subman.model.Subscription;
import javafx.collections.ListChangeListener;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Comparator;

public class HomeView extends HBox {

    private final SubscriptionList upcoming = new SubscriptionList("Upcoming payments", "View All");
    private final SubscriptionList pinned = new SubscriptionList("Pinned", "Manage");

    public HomeView() {
        super(20);
        getStylesheets().add(getClass().getResource("/home.css").toExternalForm());
        getStyleClass().add("root");

        VBox.setVgrow(pinned, Priority.ALWAYS);
        refresh();
        // subs added / edited / deleted on the subscriptions page show up here too
        AppData.subscriptions().addListener((ListChangeListener<Subscription>) change -> refresh());

        // Left: spending card with pinned list below. Right: upcoming payments.
        VBox left = new VBox(20, new MainCard(), pinned);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(upcoming, Priority.ALWAYS);

        getChildren().addAll(left, upcoming);
    }

    private void refresh() {
        upcoming.setSubscriptions(AppData.subscriptions().stream()
                .sorted(Comparator.comparing(Subscription::nextBillingDate))
                .toList());
        pinned.setSubscriptions(AppData.subscriptions().stream().filter(Subscription::pinned).toList());
    }
}
