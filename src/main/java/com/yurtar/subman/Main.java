package com.yurtar.subman;

import com.yurtar.subman.home.HomeView;
import com.yurtar.subman.lock.LockScreen;
import com.yurtar.subman.model.AppData;
import com.yurtar.subman.model.AppSettings;
import com.yurtar.subman.settings.SettingsView;
import com.yurtar.subman.sidebar.Page;
import com.yurtar.subman.subs.SubscriptionsView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.HBox;

import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;

import com.yurtar.subman.sidebar.SideBarView;

public class Main extends Application {

  private final Map<Page, Node> pages = new EnumMap<>(Page.class);
  private final HBox layout = new HBox();

  private final SideBarView sideBar;

  public Main() {
    sideBar = new SideBarView(this::navigate);
  }

  @Override
  public void start(Stage stage) throws IOException {
    // All available default fonts inb JavaFX
    // Font.getFamilies().forEach(System.out::println);

    /* TODO:
        Settings/Account View: {
          Sync and create account are only UI for now:
          send changes and the new account to the API
        }
    */

    // everything comes from the local database, the pages need it before they are created
    try {
      AppData.load();
      AppSettings.load();
    } catch (SQLException e) {
      Alert alert = new Alert(Alert.AlertType.ERROR,
              "Can't connect to the local database.\n\n" + e.getMessage()
                      + "\n\nCheck that PostgreSQL is running and db.properties is correct.");
      alert.setHeaderText("Database error");
      alert.showAndWait();
      Platform.exit();
      return;
    }

    pages.put(Page.HOME, new HomeView());
    pages.put(Page.SETTINGS, new SettingsView());
    pages.put(Page.SUBSCRIPTIONS, new SubscriptionsView());

    pages.values().forEach(page -> HBox.setHgrow(page, Priority.ALWAYS));

    layout.getChildren().addAll(sideBar, pages.get(Page.HOME));
    navigate(Page.HOME);

    // StackPane so popups (like add subscription) can be shown on top of the whole app
    Scene scene = new Scene(new StackPane(layout), 900, 600);
    scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
    
    stage.setTitle("Sub Man");
    stage.setScene(scene);
    stage.show();

    sideBar.setOnLock(() -> new LockScreen().show(scene));

    // PIN set in settings = ask for it every time the app starts
    if (AppSettings.hasPin()) {
      new LockScreen().show(scene);
    }
  }

  private void navigate(Page page) {
    layout.getChildren().set(1, pages.get(page));
    sideBar.setActive(page);
  }

  public static void main(String[] args) {
    launch(args);
  }
}
