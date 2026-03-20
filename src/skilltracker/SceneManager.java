package skilltracker;

import javafx.scene.Scene;
import javafx.stage.Stage;

// SceneManager holds the main window (Stage) and switches screens for us.
// Every screen calls SceneManager to navigate to another screen.

public class SceneManager {

    private static Stage primaryStage;

    // Called once at startup to register the window
    public static void setStage(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Skill Progress Tracker");
      
        primaryStage.setResizable(false);
    }

    // Call this to switch to any screen
    public static void switchScene(Scene scene) {
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static Stage getStage() {
        return primaryStage;
    }
}