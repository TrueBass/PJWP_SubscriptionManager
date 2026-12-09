package com.yurtar.subman.settings;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

// One clickable row in a settings group:
// icon on the left, title (+ optional grey subtitle), optional value and a chevron on the right.
public class SettingsRow extends HBox {

  private final Label title = new Label();
  private final Label subtitle = new Label();
  private final Label value = new Label();
  private final FontIcon chevron = new FontIcon("mdi2c-chevron-right");

  public SettingsRow(Node leading, String title) {
    super(12);
    getStyleClass().add("settings-row");
    setAlignment(Pos.CENTER_LEFT);

    this.title.setText(title);
    this.title.getStyleClass().add("settings-row-title");
    subtitle.getStyleClass().add("settings-row-subtitle");
    VBox text = new VBox(2, this.title, subtitle);
    text.setAlignment(Pos.CENTER_LEFT);
    HBox.setHgrow(text, Priority.ALWAYS);

    value.getStyleClass().add("settings-row-value");
    value.setMinWidth(Region.USE_PREF_SIZE);

    chevron.getStyleClass().add("settings-chevron");

    getChildren().addAll(leading, text, value, chevron);
    setSubtitle(null);
    setValue(null);
  }

  // rounded square with an icon, the default left part of a row
  public static StackPane iconTile(String iconCode) {
    StackPane tile = new StackPane(new FontIcon(iconCode));
    tile.getStyleClass().add("settings-icon-tile");
    return tile;
  }

  public void setTitle(String text) {
    title.setText(text);
  }

  // null hides the subtitle
  public void setSubtitle(String text) {
    show(subtitle, text);
  }

  // grey text right before the chevron, null hides it
  public void setValue(String text) {
    show(value, text);
  }

  // rows that do an action right away (like "Add payment method") have no chevron
  public void setChevronVisible(boolean visible) {
    chevron.setVisible(visible);
    chevron.setManaged(visible);
  }

  // puts something (like a switch) on the right instead of the chevron
  public void setTrailing(Node node) {
    getChildren().add(getChildren().indexOf(chevron), node);
    setChevronVisible(false);
  }

  public void setSelected(boolean selected) {
    getStyleClass().remove("settings-row-selected");
    if (selected) {
      getStyleClass().add("settings-row-selected");
    }
  }

  private static void show(Label label, String text) {
    label.setText(text == null ? "" : text);
    label.setVisible(text != null);
    label.setManaged(text != null);
  }
}
