package com.yurtar.subman.common.components;

import com.yurtar.subman.model.Subscription;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

// Scrollable list of subscription cards, with an optional title above it
// and an optional text shown when there are no cards.
public class SubscriptionList extends VBox {

  private final VBox items = new VBox(8);
  private final Label emptyText = new Label();
  private Consumer<Subscription> onSelect;
  private Subscription selected;

  // List without the title row (the page has its own header)
  public SubscriptionList() {
    this(null);
  }

  public SubscriptionList(String title) {
    super(10);
    getStylesheets().add(getClass().getResource("/subscription.css").toExternalForm());
    getStyleClass().add("sub-list");

    if (title != null) {
      Label titleLabel = new Label(title);
      titleLabel.getStyleClass().add("sub-list-title");
      getChildren().add(titleLabel);
    }

    emptyText.getStyleClass().add("sub-list-empty");
    emptyText.setWrapText(true);
    getChildren().add(emptyText);
    updateEmptyText();

    items.getStyleClass().add("sub-items");

    ScrollPane scroll = new ScrollPane(items);
    scroll.getStyleClass().add("sub-scroll");
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    VBox.setVgrow(scroll, Priority.ALWAYS);

    getChildren().add(scroll);
  }

  public void setSubscriptions(List<Subscription> subs) {
    items.getChildren().setAll(subs.stream().map(this::makeCard).toList());
    updateEmptyText();
  }

  // text shown instead of the cards when the list is empty, null = show nothing
  public void setEmptyText(String text) {
    emptyText.setText(text == null ? "" : text);
    updateEmptyText();
  }

  private void updateEmptyText() {
    boolean show = items.getChildren().isEmpty() && !emptyText.getText().isEmpty();
    emptyText.setVisible(show);
    emptyText.setManaged(show);
  }

  // makes cards clickable, the clicked one gets highlighted
  public void setOnSelect(Consumer<Subscription> onSelect) {
    this.onSelect = onSelect;
  }

  public void setSelected(Subscription sub) {
    selected = sub;
    for (var node : items.getChildren()) {
      SubscriptionCard card = (SubscriptionCard) node;
      card.getStyleClass().remove("sub-card-selected");
      if (card.getSubscription().equals(sub)) {
        card.getStyleClass().add("sub-card-selected");
      }
    }
  }

  private SubscriptionCard makeCard(Subscription sub) {
    SubscriptionCard card = new SubscriptionCard(sub);
    if (onSelect != null) {
      card.getStyleClass().add("sub-card-clickable");
      if (sub.equals(selected)) {
        card.getStyleClass().add("sub-card-selected");
      }
      card.setOnMouseClicked(e -> {
        setSelected(sub);
        onSelect.accept(sub);
      });
    }
    return card;
  }
}
