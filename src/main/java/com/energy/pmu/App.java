package com.energy.pmu;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.prefs.Preferences;

public class App extends Application {

    private static Scene scene;

    private static final Preferences preferences =
            Preferences.userNodeForPackage(App.class);

    private static boolean darkMode =
            preferences.getBoolean("darkMode", false);

    @Override
    public void start(Stage stage) throws IOException {

        scene = new Scene(loadFXML("login"), 1200, 750);

        setupWindowThemeListener();

        applyTheme();

        stage.setTitle("Energy Project Management System");
        stage.setScene(scene);

        stage.setMinWidth(1000);
        stage.setMinHeight(650);

        stage.centerOnScreen();
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {

        scene.setRoot(loadFXML(fxml));

        applyTheme();
    }

    public static boolean isDarkMode() {

        return darkMode;
    }

    public static void toggleTheme() {

        darkMode = !darkMode;

        preferences.putBoolean("darkMode", darkMode);

        applyTheme();
    }

    private static void setupWindowThemeListener() {

        Window.getWindows().addListener(
                (ListChangeListener<Window>) change -> {

            while (change.next()) {

                if (change.wasAdded()) {

                    for (Window window : change.getAddedSubList()) {

                        Platform.runLater(() ->
                                applyThemeToWindow(window)
                        );
                    }
                }
            }
        });
    }

    private static void applyTheme() {

        if (scene != null) {

            applyThemeToScene(scene);
        }

        for (Window window : Window.getWindows()) {

            applyThemeToWindow(window);
        }
    }

    private static void applyThemeToWindow(Window window) {

        if (window == null || window.getScene() == null) {
            return;
        }

        applyThemeToScene(window.getScene());
    }

    private static void applyThemeToScene(Scene targetScene) {

        if (targetScene == null || targetScene.getRoot() == null) {
            return;
        }

        Parent root = targetScene.getRoot();

        root.getStyleClass().remove("dark-mode");

        if (darkMode) {

            root.getStyleClass().add("dark-mode");
        }

        root.applyCss();
        root.requestLayout();
    }

    private static Parent loadFXML(String fxml)
            throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(
                App.class.getResource(fxml + ".fxml")
        );

        return fxmlLoader.load();
    }

    public static void main(String[] args) {

        launch();
    }
}