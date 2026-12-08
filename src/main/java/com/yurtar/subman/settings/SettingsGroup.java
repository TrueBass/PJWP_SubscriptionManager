package com.yurtar.subman.settings;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// Grey section title with a rounded card of rows under it, rows are split by thin lines.
public class SettingsGroup extends VBox {

  private final VBox card = new VBox();
  // lines start where the row text starts, not under the icon
  private final double dividerInset;

  public SettingsGroup(String title, double dividerInset) {
    super(8);
    this.dividerInset = dividerInset;

    Label label = new Label(title);
    label.getStyleClass().add("settings-section");
    card.getStyleClass().add("settings-group");

    getChildren().addAll(label, card);
  }

  // removes all rows, to fill the group again after the data changed
  public void clear() {
    card.getChildren().clear();
  }

  public void addRow(Node row) {
    if (!card.getChildren().isEmpty()) {
      Region divider = new Region();
      divider.getStyleClass().add("settings-divider");
      VBox.setMargin(divider, new Insets(0, 0, 0, dividerInset));
      card.getChildren().add(divider);
    }
    card.getChildren().add(row);
  }
}
