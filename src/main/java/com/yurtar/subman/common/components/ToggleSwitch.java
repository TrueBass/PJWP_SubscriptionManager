package com.yurtar.subman.common.components;

import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

// On/off switch like on the phone (JavaFX doesn't have one). Click toggles it.
public class ToggleSwitch extends StackPane {

  private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
  // how far the thumb moves: track width 40 - thumb 18 - padding 2 * 2
  private static final double THUMB_TRAVEL = 18;

  private final BooleanProperty selected = new SimpleBooleanProperty(false);
  private final Region thumb = new Region();
  private final TranslateTransition slide = new TranslateTransition(Duration.millis(120), thumb);

  public ToggleSwitch() {
    getStylesheets().add(ToggleSwitch.class.getResource("/toggle-switch.css").toExternalForm());
    getStyleClass().add("toggle-switch");
    thumb.getStyleClass().add("toggle-switch-thumb");
    StackPane.setAlignment(thumb, Pos.CENTER_LEFT);
    getChildren().add(thumb);

    setOnMouseClicked(e -> {
      setSelected(!isSelected());
      e.consume(); // so the row under it doesn't get the click too
    });
    selected.addListener((obs, wasOn, on) -> update(true));
    update(false);
  }

  public BooleanProperty selectedProperty() {
    return selected;
  }

  public boolean isSelected() {
    return selected.get();
  }

  public void setSelected(boolean on) {
    selected.set(on);
  }

  private void update(boolean animate) {
    pseudoClassStateChanged(SELECTED, isSelected());
    double x = isSelected() ? THUMB_TRAVEL : 0;
    if (animate) {
      slide.stop();
      slide.setToX(x);
      slide.playFromStart();
    } else {
      thumb.setTranslateX(x);
    }
  }
}
