package com.yurtar.subman.sidebar;

import com.yurtar.subman.model.AppSettings;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import org.kordamp.ikonli.javafx.FontIcon;

public class SideBarView extends BorderPane {


    private final Map<Page, Button> buttons = new EnumMap<>(Page.class);
    private final Button lock = new Button("Lock", new FontIcon("mdi2l-lock-outline"));

    public SideBarView(Consumer<Page> onNavigate) {
        getStylesheets().add(getClass().getResource("/sidebar.css").toExternalForm());
        getStyleClass().add("sidebar");

        for(Page page: Page.values()) {
            Button btn = new Button(page.getTitle());
            btn.setOnAction(event -> onNavigate.accept(page));
            buttons.put(page, btn);
        }

        VBox centerContent = new VBox(8);
        centerContent.getChildren().addAll(buttons.values());
        setCenter(centerContent);

        // lock button at the bottom, only when a PIN is set in settings (there's nothing to unlock with otherwise)
        lock.getStyleClass().add("lock-btn");
        lock.visibleProperty().bind(AppSettings.pinSetProperty());
        lock.managedProperty().bind(AppSettings.pinSetProperty());
        setBottom(lock);
    }

    public void setOnLock(Runnable onLock) {
        lock.setOnAction(event -> onLock.run());
    }

    public void setActive(Page page) {
        buttons.values().forEach(b -> b.getStyleClass().remove("active-btn"));
        buttons.get(page).getStyleClass().add("active-btn");
    }
}
