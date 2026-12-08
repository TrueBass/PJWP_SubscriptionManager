package com.yurtar.subman.common.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

// Building blocks for forms styled by form.css (subscription form, settings forms).
public class FormRows {

  // small grey uppercase header above a group of rows
  public static Label section(String text) {
    Label l = new Label(text);
    l.getStyleClass().add("form-section");
    return l;
  }

  // dark rounded row: label on the left, input on the right
  public static HBox row(String label, Node input) {
    HBox row = new HBox(8);
    row.getStyleClass().add("form-row");
    row.setAlignment(Pos.CENTER_LEFT);
    if (label != null) {
      Label l = new Label(label);
      l.getStyleClass().add("form-row-label");
      l.setMinWidth(Region.USE_PREF_SIZE); // don't cut the label to "Next pay..."
      Region spacer = new Region();
      HBox.setHgrow(spacer, Priority.ALWAYS);
      row.getChildren().addAll(l, spacer);
    }
    row.getChildren().add(input);
    return row;
  }
}
