package skilltracker;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.sql.SQLException;

public class RegisterScreen {

    private Scene scene;

    private static final String BG         = "#0D1117";
    private static final String CARD       = "#161B22";
    private static final String BORDER     = "#30363D";
    private static final String ACCENT     = "#58A6FF";
    private static final String GREEN      = "#3FB950";
    private static final String RED        = "#F85149";
    private static final String TEXT       = "#E6EDF3";
    private static final String TEXT_MUTED = "#8B949E";

    public RegisterScreen() { buildUI(); }

    private void buildUI() {

        // ── Header ─────────────────────────────────────────────────────
        Label icon = new Label("◈");
        icon.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        icon.setTextFill(Color.web(ACCENT));

        Label title = new Label("Create Account");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(TEXT));

        Label sub = new Label("Fill in your details to register.");
        sub.setFont(Font.font("Arial", FontPosture.ITALIC, 13));
        sub.setTextFill(Color.web(TEXT_MUTED));

        VBox header = new VBox(4, icon, title, sub);
        header.setAlignment(Pos.CENTER);

        // ── Fields ─────────────────────────────────────────────────────
        TextField     usernameField = darkField("Username");
        TextField     emailField    = darkField("Email address");
        PasswordField passField     = new PasswordField();
        PasswordField confirmField  = new PasswordField();
        passField.setPromptText("Password  (min 6 characters)");
        confirmField.setPromptText("Confirm password");
        applyFieldStyle(passField);
        applyFieldStyle(confirmField);

        // ── Status ─────────────────────────────────────────────────────
        Label statusLabel = new Label("");
        statusLabel.setFont(Font.font("Arial", 12));
        statusLabel.setMinHeight(18);

        // ── Buttons ────────────────────────────────────────────────────
        Button registerBtn = solidButton("Create Account", GREEN);
        Button backBtn     = outlineButton("← Back to Login", ACCENT);
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setMaxWidth(Double.MAX_VALUE);

        // ── Register action ────────────────────────────────────────────
        registerBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email    = emailField.getText().trim();
            String pass     = passField.getText();
            String confirm  = confirmField.getText();

            if (username.isEmpty() || email.isEmpty() ||
                pass.isEmpty() || confirm.isEmpty()) {
                setStatus(statusLabel, "Please fill in all fields.", RED);
                return;
            }
            if (!pass.equals(confirm)) {
                setStatus(statusLabel, "Passwords do not match.", RED);
                return;
            }

            try {
                User user = new User(0, username, email);
                user.setPassword(pass);
                String hash = Integer.toHexString(pass.hashCode());

                // Save to database
                DBHelper.registerUser(user, hash);

                App.registeredUser = user;
                setStatus(statusLabel, "Account created! Redirecting...", GREEN);

                new Thread(() -> {
                    try { Thread.sleep(1000); } catch (InterruptedException ex) {}
                    javafx.application.Platform.runLater(() ->
                        SceneManager.switchScene(new LoginScreen().getScene())
                    );
                }).start();

            } catch (SQLException ex) {
                setStatus(statusLabel, "Database error: " + ex.getMessage(), RED);
            } catch (IllegalArgumentException ex) {
                setStatus(statusLabel, ex.getMessage(), RED);
            }
        });

        backBtn.setOnAction(e ->
            SceneManager.switchScene(new LoginScreen().getScene())
        );

        // ── Card ───────────────────────────────────────────────────────
        VBox card = new VBox(14,
            usernameField, emailField,
            passField, confirmField,
            statusLabel, registerBtn, backBtn
        );
        card.setPadding(new Insets(32, 36, 32, 36));
        card.setMaxWidth(420);
        card.setStyle(
            "-fx-background-color: " + CARD   + ";" +
            "-fx-border-color: "     + BORDER + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );
        card.setMaxWidth(420);
        card.setAlignment(Pos.CENTER);  // ← add this

        // ── Root ───────────────────────────────────────────────────────
        VBox root = new VBox(28, header, card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: " + BG + ";");

        scene = new Scene(root, 950, 600);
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

    private Button outlineButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: "   + color + ";" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: "      + color + ";" +
            "-fx-font-size: 13;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 9 18 9 18;" +
            "-fx-border-width: 1.5;"
        );
        return b;
    }

    private void setStatus(Label l, String msg, String color) {
        l.setText(msg);
        l.setTextFill(Color.web(color));
    }

    public Scene getScene() { return scene; }
}