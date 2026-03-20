package skilltracker;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.util.List;

public class DashboardScreen {

    private Scene scene;

    private static final String BG         = "#0D1117";
    private static final String CARD       = "#161B22";
    private static final String BORDER     = "#30363D";
    private static final String ACCENT     = "#58A6FF";
    private static final String GREEN      = "#3FB950";
    private static final String PURPLE     = "#BC8CFF";
    private static final String RED        = "#F85149";
    private static final String TEXT       = "#E6EDF3";
    private static final String TEXT_MUTED = "#8B949E";

    public DashboardScreen() { buildUI(); }

    private void buildUI() {

        // ── Top bar ────────────────────────────────────────────────────
        String name = App.loggedInUser != null ? App.loggedInUser.getName() : "User";

        Label greeting = new Label("Good day, " + name + " ◈");
        greeting.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        greeting.setTextFill(Color.web(TEXT));

        Label sub = new Label("Here is your learning progress at a glance.");
        sub.setFont(Font.font("Arial", 13));
        sub.setTextFill(Color.web(TEXT_MUTED));

        VBox topText = new VBox(4, greeting, sub);

        Button logoutBtn = ghostButton("Logout", RED);
        logoutBtn.setOnAction(e -> {
            App.loggedInUser = null;
            SceneManager.switchScene(new LoginScreen().getScene());
        });

        HBox topBar = new HBox(topText, logoutBtn);
        HBox.setHgrow(topText, Priority.ALWAYS);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 10, 0));

        // ── Stats row (3 stat cards) ────────────────────────────────────
        int    totalSkills   = App.skillManager.getAllSkills().size();
        double overall       = computeOverall();
        int    weekSessions  = App.sessionManager.getConsistencyScore();

        HBox statsRow = new HBox(14,
            statCard("Total Skills",      String.valueOf(totalSkills),   ACCENT),
            statCard("Overall Progress",  String.format("%.1f%%", overall), GREEN),
            statCard("Sessions This Week", String.valueOf(weekSessions), PURPLE)
        );
        statsRow.setAlignment(Pos.CENTER);

        // ── Overall progress bar ───────────────────────────────────────
        Label progLabel = new Label("Overall Progress");
        progLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        progLabel.setTextFill(Color.web(TEXT_MUTED));

        ProgressBar bar = new ProgressBar(overall / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(14);
        bar.setStyle("-fx-accent: " + ACCENT + "; -fx-background-color: #30363D; -fx-background-radius: 8; -fx-background-insets: 0;");

        Label pct = new Label(String.format("%.1f%%", overall));
        pct.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        pct.setTextFill(Color.web(ACCENT));

        HBox barRow = new HBox(10, bar, pct);
        HBox.setHgrow(bar, Priority.ALWAYS);
        barRow.setAlignment(Pos.CENTER_LEFT);

        VBox progressSection = new VBox(8, progLabel, barRow);

        // ── Skills table ───────────────────────────────────────────────
        Label tableTitle = new Label("Skills Overview");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        tableTitle.setTextFill(Color.web(TEXT));

        VBox tableBox = new VBox(0);
        tableBox.setStyle(
            "-fx-background-color: " + CARD + ";" +
            "-fx-border-color: "     + BORDER + ";" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );

        // Header row
        tableBox.getChildren().add(tableHeaderRow());

        List<Skill> skills = App.skillManager.getAllSkills();
        if (skills.isEmpty()) {
            Label empty = new Label("  No skills yet — add one from Manage Skills.");
            empty.setTextFill(Color.web(TEXT_MUTED));
            empty.setFont(Font.font("Arial", 13));
            empty.setPadding(new Insets(14));
            tableBox.getChildren().add(empty);
        } else {
            for (int i = 0; i < skills.size(); i++) {
                Skill s = skills.get(i);
                tableBox.getChildren().add(
                    tableDataRow(
                        s.getName(),
                        s.getTopics().size() + " topic(s)",
                        String.format("%.0f%%", s.calculateProgress()),
                        s.getStatus(),
                        i % 2 == 0
                    )
                );
            }
        }

        // ── Nav buttons ────────────────────────────────────────────────
        Button manageBtn  = navButton("⊞  Manage Skills", ACCENT);
        Button sessionBtn = navButton("⊕  Log Session",   PURPLE);

        manageBtn.setOnAction(e ->
            SceneManager.switchScene(new SkillScreen().getScene()));
        sessionBtn.setOnAction(e ->
            SceneManager.switchScene(new SessionScreen().getScene()));

        HBox navRow = new HBox(14, manageBtn, sessionBtn);
        navRow.setAlignment(Pos.CENTER);

        // ── Main card ──────────────────────────────────────────────────
        VBox card = new VBox(18,
            topBar,
            statsRow,
            separator(),
            progressSection,
            separator(),
            tableTitle, tableBox,
            navRow
        );
        card.setPadding(new Insets(28));
        card.setStyle(
            "-fx-background-color: " + CARD + ";" +
            "-fx-border-color: "     + BORDER + ";" +
            "-fx-border-radius: 14;" +
            "-fx-background-radius: 14;"
        );

        // ── Root ───────────────────────────────────────────────────────
        VBox root = new VBox(card);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: " + BG + ";");

        scene = new Scene(root, 750, 600);
    }

    // ── Stat card widget ───────────────────────────────────────────────
    private VBox statCard(String label, String value, String accent) {
        Label val = new Label(value);
        val.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        val.setTextFill(Color.web(accent));

        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", 12));
        lbl.setTextFill(Color.web("#8B949E"));

        VBox box = new VBox(4, val, lbl);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(16, 24, 16, 24));
        box.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-border-color: "   + accent + ";" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;" +
            "-fx-border-width: 1.5;"
        );
        box.setPrefWidth(190);
        return box;
    }

    // ── Table helpers ──────────────────────────────────────────────────
    private HBox tableHeaderRow() {
        HBox row = new HBox(
            tableCell("Skill",    220, true),
            tableCell("Topics",   110, true),
            tableCell("Progress", 120, true),
            tableCell("Status",   120, true)
        );
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: #1C2128; -fx-background-radius: 10 10 0 0;");
        return row;
    }

    private HBox tableDataRow(String name, String topics,
                               String prog, String status, boolean alt) {
        HBox row = new HBox(
            tableCell(name,   220, false),
            tableCell(topics, 110, false),
            tableCell(prog,   120, false),
            tableCell(status, 120, false)
        );
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: " + (alt ? "#161B22" : "#0D1117") + ";");
        return row;
    }

    private Label tableCell(String text, double width, boolean header) {
        Label l = new Label(text);
        l.setMinWidth(width);
        l.setMaxWidth(width);
        l.setFont(Font.font("Arial", header ? FontWeight.BOLD : FontWeight.NORMAL, 13));
        l.setTextFill(Color.web(header ? "#8B949E" : TEXT));
        return l;
    }

    // ── Button helpers ─────────────────────────────────────────────────
    private Button navButton(String text, String color) {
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

    private Button ghostButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 13;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 6 12 6 12;" +
            "-fx-border-color: transparent;"
        );
        return b;
    }

    private Separator separator() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color: #30363D;");
        return s;
    }

    private double computeOverall() {
        List<Skill> skills = App.skillManager.getAllSkills();
        if (skills.isEmpty()) return 0.0;
        double total = 0;
        for (Skill s : skills) total += s.calculateProgress();
        return total / skills.size();
    }

    public Scene getScene() { return scene; }
}