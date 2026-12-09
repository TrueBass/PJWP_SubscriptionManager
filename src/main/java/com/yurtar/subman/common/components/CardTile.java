package com.yurtar.subman.common.components;

import com.yurtar.subman.model.PaymentMethodType;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.kordamp.ikonli.javafx.FontIcon;

// Small 42x30 tile showing the payment method type (settings rows, payment method picker).
public class CardTile extends StackPane {

  public CardTile(PaymentMethodType type) {
    getStylesheets().add(CardTile.class.getResource("/card-tile.css").toExternalForm());
    getStyleClass().add("card-tile");
    switch (type) {
      case CREDIT_CARD -> tile("card-tile-credit", new FontIcon("mdi2c-credit-card-outline"));
      case DEBIT_CARD -> tile("card-tile-debit", new FontIcon("mdi2c-credit-card"));
      case PAYPAL -> {
        // no PayPal icon in ikonli, so it's text like the VISA tile in Figma
        Label logo = new Label("PayPal");
        logo.getStyleClass().add("card-tile-paypal-text");
        tile("card-tile-paypal", logo);
      }
      case BANK_TRANSFER -> tile("card-tile-bank", new FontIcon("mdi2b-bank-outline"));
      case CASH_ON_DELIVERY -> tile("card-tile-cash", new FontIcon("mdi2c-cash"));
    }
  }

  // dashed tile with a plus, for the "Add payment method" row
  public static StackPane addTile() {
    StackPane tile = new StackPane(new FontIcon("mdi2p-plus"));
    tile.getStylesheets().add(CardTile.class.getResource("/card-tile.css").toExternalForm());
    tile.getStyleClass().addAll("card-tile", "card-tile-add");
    return tile;
  }

  private void tile(String styleClass, Node content) {
    getStyleClass().add(styleClass);
    getChildren().add(content);
  }
}
