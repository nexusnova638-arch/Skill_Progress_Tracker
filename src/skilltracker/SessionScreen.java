package skilltracker;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.util.List;

public class SessionScreen {

    private Scene scene;
    private int   nextSessionId = 1;

    private static final String BG         = "#0D1117";
    private static final String CARD       = "#161B22";
    private static final String BORDER     = "#30363D";
    private static final String ACCENT     = "#58A6FF";
    private static final String GREEN      = "#3FB950";
    private static final String PURPLE     = "#BC8CFF";
    private static final String RED        = "#F85149";
    private static final String TEXT       = "#E6EDF3";
    private static final String TEXT_MUTED = "#8B949E";

    public SessionScreen() { buildUI(); }

    private void buildUI() {

        // ── Title ──────────────────────────────────────────────────────
        Label title = new Label("⊕  Log a Study Session");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(TEXT));

        Label sub = new Label("Record how long you practised a skill today.");
        sub.setFont(Font.font("Arial", 13));
        sub.setTextFill(Color.web(TEXT_MUTED));

        // ── Skill picker ───────────────────────────────────────────────
        Label pickLabel = new Label("Select Skill");
        pickLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        pickLabel.setTextFill(Color.web(TEXT_MUTED));

        ComboBox<String> skillPicker = new ComboBox<>();
        skillPicker.setPromptText("Choose a skill...");
        skillPicker.setMaxWidth(Double.MAX_VALUE);
        skillPicker.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-border-color: #30363D;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: #E6EDF3;" +
            "-fx-font-size: 13;"
        );

        List<Skill> skills = App.skillManager.getAllSkills();
        for (Skill s : skills)
            skillPicker.getItems().add(s.getId() + " — " + s.getName());

        if (skills.isEmpty()) {
            skillPicker.setDisable(true);
            skillPicker.setPromptText("No skills found — add one first.");
        }

        // ── Duration input ─────────────────────────────────────────────
        Label durLabel = new Label("Duration  (minutes)");
        durLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        durLabel.setTextFill(Color.web(TEXT_MUTED));

        TextField durField = darkField("e.g. 45");
        durField.setMaxWidth(Double.MAX_VALUE);

        // ── Status ─────────────────────────────────────────────────────
        Label statusLabel = new Label("");
        statusLabel.setFont(Font.font("Arial", 13));
        statusLabel.setMinHeight(18);

        // ── Log button ─────────────────────────────────────────────────
        Button logBtn = solidButton("⊕  Log Session", PURPLE);
        logBtn.setMaxWidth(Double.MAX_VALUE);

        logBtn.setOnAction(e -> {
            String sel = skillPicker.getValue();
            String dur = durField.getText().trim();
            if (sel == null) {
                setStatus(statusLabel, "Please select a skill.", RED);
                return;
            }
            if (dur.isEmpty()) {
                setStatus(statusLabel, "Please enter a duration.", RED);
                return;
            }
            try {
                int duration = Integer.parseInt(dur);
                int skillId  = Integer.parseInt(sel.split(" — ")[0]);
                Session s = new Session(nextSessionId++, skillId, duration);
                App.sessionManager.recordSession(s);

                // Save to database
                DBHelper.saveSession(s, App.loggedInUser.getId());

                setStatus(statusLabel, "Session logged — " + duration + " mins!", GREEN);
                durField.clear();
                skillPicker.setValue(null);
            } catch (NumberFormatException ex) {
                setStatus(statusLabel, "Duration must be a whole number.", RED);
            } catch (Exception ex) {
                setStatus(statusLabel, ex.getMessage(), RED);
            }
        });

        // ── Form card ──────────────────────────────────────────────────
        VBox formCard = new VBox(14,
            pickLabel, skillPicker,
            durLabel,  durField,
            statusLabel, logBtn
        );
        formCard.setPadding(new Insets(24));
        formCard.setStyle(cardStyle());

        // ── Stats card ─────────────────────────────────────────────────
        Label statsTitle = new Label("Session Statistics");
        statsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statsTitle.setTextFill(Color.web(ACCENT));

        Label avgLabel   = new Label("Average session duration:   —");
        Label scoreLabel = new Label("Sessions logged this week:  —");
        avgLabel.setFont(Font.font("Arial", 13));
        scoreLabel.setFont(Font.font("Arial", 13));
        avgLabel.setTextFill(Color.web(TEXT));
        scoreLabel.setTextFill(Color.web(TEXT));

        Button refreshBtn = outlineButton("Refresh Stats", ACCENT);
        refreshBtn.setOnAction(e -> {
            double avg   = App.sessionManager.calculateAverage();
            int    score = App.sessionManager.getConsistencyScore();
            avgLabel.setText(
                "Average session duration:   " + String.format("%.1f", avg) + " mins");
            scoreLabel.setText(
                "Sessions logged this week:  " + score);
        });

        VBox statsCard = new VBox(12,
            statsTitle, avgLabel, scoreLabel, refreshBtn
        );
        statsCard.setPadding(new Insets(24));
        statsCard.setStyle(cardStyle());

        // ── Two columns ────────────────────────────────────────────────
        HBox columns = new HBox(16, formCard, statsCard);
        HBox.setHgrow(formCard,  Priority.ALWAYS);
        HBox.setHgrow(statsCard, Priority.ALWAYS);

        // ── Back button ────────────────────────────────────────────────
        Button backBtn = outlineButton("← Back to Dashboard", RED);
        backBtn.setOnAction(e ->
            SceneManager.switchScene(new DashboardScreen().getScene()));

        // ── Root ───────────────────────────────────────────────────────
        VBox root = new VBox(20,
            new VBox(4, title, sub),
            columns,
            backBtn
        );
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_LEFT);
        root.setStyle("-fx-background-color: " + BG + ";");

        scene = new Scene(root, 750, 600);
    }

    // ── Style helpers ──────────────────────────────────────────────────
    private TextField darkField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-border-color: #30363D;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: #E6EDF3;" +
            "-fx-prompt-text-fill: #8B949E;" +
            "-fx-padding: 9;" +
            "-fx-font-size: 13;"
        );
        return f;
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
            "-fx-padding: 8 18 8 18;" +
            "-fx-border-width: 1.5;"
        );
        return b;
    }

    private String cardStyle() {
        return "-fx-background-color: " + CARD   + ";" +
               "-fx-border-color: "     + BORDER + ";" +
               "-fx-border-radius: 12;" +
               "-fx-background-radius: 12;";
    }

    private void setStatus(Label l, String msg, String color) {
        l.setText(msg);
        l.setTextFill(Color.web(color));
    }

    public Scene getScene() { return scene; }
}