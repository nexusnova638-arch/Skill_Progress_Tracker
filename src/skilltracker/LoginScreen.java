package skilltracker;

import java.sql.SQLException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

public class LoginScreen {

    private Scene scene;

    private static final String BG         = "#0D1117";
    private static final String CARD       = "#161B22";
    private static final String BORDER     = "#30363D";
    private static final String ACCENT     = "#58A6FF";
    private static final String GREEN      = "#3FB950";
    private static final String RED        = "#F85149";
    private static final String TEXT       = "#E6EDF3";
    private static final String TEXT_MUTED = "#8B949E";

    public LoginScreen() { buildUI(); }

    private void buildUI() {

        // ── Header ─────────────────────────────────────────────────────
        Label icon = new Label("◈");
        icon.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        icon.setTextFill(Color.web(ACCENT));

        Label appName = new Label("Skill Progress Tracker");
        appName.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        appName.setTextFill(Color.web(TEXT));

        Label tagline = new Label("Track · Learn · Grow");
        tagline.setFont(Font.font("Itallic", FontPosture.ITALIC, 13));
        tagline.setTextFill(Color.web(TEXT_MUTED));

        VBox header = new VBox(4, icon, appName, tagline);
        header.setAlignment(Pos.CENTER);

        // ── Fields ─────────────────────────────────────────────────────
        TextField usernameField = darkField("Username");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        applyFieldStyle(passField);

        // ── Status ─────────────────────────────────────────────────────
        Label statusLabel = new Label("");
        statusLabel.setFont(Font.font("Arial", 12));
        statusLabel.setMinHeight(18);

        // ── Buttons ────────────────────────────────────────────────────
        Button loginBtn    = solidButton("Login",    ACCENT);
        Button registerBtn = solidButton("Register", GREEN);
        loginBtn.setPrefWidth(160);
        registerBtn.setPrefWidth(160);

        // ── Login action ───────────────────────────────────────────────
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String pass     = passField.getText();

            if (username.isEmpty() || pass.isEmpty()) {
                setStatus(statusLabel, "Please fill in all fields.", RED);
                return;
            }

            try {
                String hash = Integer.toHexString(pass.hashCode());

                // Check against database
                User user = DBHelper.loginUser(username, hash);

                if (user != null) {
                    App.loggedInUser = user;

                    // Load this user's skills and sessions from DB
                    App.skillManager  = new SkillManager();
                    App.sessionManager = new SessionManager();
                    DBHelper.loadSkills(user.getId());
                    DBHelper.loadSessions(user.getId());

                    SceneManager.switchScene(new DashboardScreen().getScene());
                } else {
                    setStatus(statusLabel, "Incorrect username or password.", RED);
                }

            } catch (SQLException ex) {
                setStatus(statusLabel, "Database error: " + ex.getMessage(), RED);
            }
        });

        // ── Register button directs to RegisterScreen ──────────────────
        registerBtn.setOnAction(e ->
            SceneManager.switchScene(new RegisterScreen().getScene())
        );

        HBox btnRow = new HBox(14, loginBtn, registerBtn);
        btnRow.setAlignment(Pos.CENTER);

        // ── Card ───────────────────────────────────────────────────────
        VBox card = new VBox(16, usernameField, passField, statusLabel, btnRow);
        card.setPadding(new Insets(32, 36, 32, 36));
        card.setMaxWidth(410);
        card.setStyle(
            "-fx-background-color: " + CARD   + ";" +
            "-fx-border-color: "     + BORDER + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );

        // ── Root ───────────────────────────────────────────────────────
        VBox root = new VBox(28, header, card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(60));
        root.setStyle("-fx-background-color: " + BG + ";");

        scene = new Scene(root, 750, 550);
    }

    private TextField darkField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        applyFieldStyle(f);
        return f;
    }

    private void applyFieldStyle(TextInputControl f) {
        f.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-border-color: #30363D;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: #E6EDF3;" +
            "-fx-prompt-text-fill: #8B949E;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 13;"
        );
        f.setMaxWidth(Double.MAX_VALUE);
    }

    private Button solidButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: #0D1117;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10 20 10 20;"
        );
        return b;
    }

    private void setStatus(Label l, String msg, String color) {
        l.setText(msg);
        l.setTextFill(Color.web(color));
    }

    public Scene getScene() { return scene; }
}