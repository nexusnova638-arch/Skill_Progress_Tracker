package skilltracker;

import javafx.application.Application;
import javafx.stage.Stage;

// App is the starting point of the JavaFX application.
// JavaFX always needs a class that extends Application.

public class App extends Application {

    // Shared data managers — one instance used by all screens
    public static SkillManager    skillManager    = new SkillManager();
    public static SessionManager  sessionManager  = new SessionManager();
    
    public static User registeredUser = null;   
    public static User loggedInUser   = null;

    @Override
    public void start(Stage stage) {
        // Register the main window
        SceneManager.setStage(stage);

        // Open the Login screen first
        LoginScreen login = new LoginScreen();
        SceneManager.switchScene(login.getScene());
    }

    public static void main(String[] args) {  //main() is where java starts
        launch(args); // this starts the JavaFX engine and then calls start()
    }			
}