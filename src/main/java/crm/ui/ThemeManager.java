package crm.ui;

import javafx.scene.Scene;
import java.util.ArrayList;
import java.util.List;

public class ThemeManager {
    private static boolean isDarkMode = false;
    private static final List<Scene> registeredScenes = new ArrayList<>();

    public static boolean isDarkMode() {
        return isDarkMode;
    }


    public static void registerScene(Scene scene) {
        if (scene == null) return;
        if (!registeredScenes.contains(scene)) {
            registeredScenes.add(scene);
        }
        applyThemeToScene(scene);
    }


    public static void toggleTheme() {
        isDarkMode = !isDarkMode;

        registeredScenes.removeIf(scene -> scene.getWindow() == null);


        for (Scene scene : registeredScenes) {
            applyThemeToScene(scene);
        }
    }

    private static void applyThemeToScene(Scene scene) {
        if (scene == null || scene.getRoot() == null) return;


        scene.getRoot().getStyleClass().removeAll("light-theme", "dark-theme");


        if (!scene.getRoot().getStyleClass().contains("root-container")) {
            scene.getRoot().getStyleClass().add("root-container");
        }

        if (isDarkMode) {
            scene.getRoot().getStyleClass().add("dark-theme");

            scene.getRoot().setStyle("-fx-background-color: #090d16;");
        } else {
            scene.getRoot().getStyleClass().add("light-theme");
            scene.getRoot().setStyle("-fx-background-color: #f1f5f9;");
        }
    }
}