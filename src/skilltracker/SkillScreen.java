package skilltracker;

import java.sql.SQLException;
import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SkillScreen {

    private Scene  scene;
    private VBox   topicBox;
    private Skill  selectedSkill;
    private VBox   skillListBox;
    private int    nextSkillId = App.skillManager.getAllSkills().size() + 1;
    private int    nextTopicId = 1;

    private static final String BG         = "#0D1117";
    private static final String CARD       = "#161B22";
    private static final String CARD2      = "#1C2128";
    private static final String BORDER     = "#30363D";
    private static final String ACCENT     = "#58A6FF";
    private static final String GREEN      = "#3FB950";
    private static final String RED        = "#F85149";
    private static final String TEXT       = "#E6EDF3";
    private static final String TEXT_MUTED = "#8B949E";

    public SkillScreen() { buildUI(); }

    private void buildUI() {

        // ── Page title ─────────────────────────────────────────────────
        Label title = new Label("⊞  Manage Skills & Topics");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(TEXT));

        Label sub = new Label("Add skills, attach topics, and mark them complete.");
        sub.setFont(Font.font("Arial", 13));
        sub.setTextFill(Color.web(TEXT_MUTED));

        // ══════════════════════════════════════════════════════════════
        //  LEFT PANEL
        // ══════════════════════════════════════════════════════════════
        Label leftTitle = new Label("Your Skills");
        leftTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        leftTitle.setTextFill(Color.web(ACCENT));

        skillListBox = new VBox(6);
        skillListBox.setPadding(new Insets(4));
        refreshSkillList();

        ScrollPane skillScroll = new ScrollPane(skillListBox);
        skillScroll.setPrefHeight(180);
        skillScroll.setFitToWidth(true);
        skillScroll.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;"
        );

        // Add skill inputs
        Label addTitle = new Label("Add New Skill");
        addTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        addTitle.setTextFill(Color.web(TEXT_MUTED));

        TextField skillNameF = darkField("Skill name  (e.g. Java)");
        TextField skillDescF = darkField("Short description  (optional)");

        Label skillStatus = new Label("");
        skillStatus.setFont(Font.font("Arial", 12));
        skillStatus.setMinHeight(16);

        Button addSkillBtn = solidButton("+ Add Skill", GREEN);
        addSkillBtn.setMaxWidth(Double.MAX_VALUE);

        addSkillBtn.setOnAction(e -> {
            String sn = skillNameF.getText().trim();
            String sd = skillDescF.getText().trim();
            if (sn.isEmpty()) {
                setStatus(skillStatus, "Skill name is required.", RED);
                return;
            }
            try {
                Skill s = new Skill(0, sn, sd.isEmpty() ? "-" : sd);
                App.skillManager.addSkill(s);

                // Save to database
                DBHelper.saveSkill(s, App.loggedInUser.getId());

                skillNameF.clear(); skillDescF.clear();
                setStatus(skillStatus, "Skill added!", GREEN);
                refreshSkillList();
            } catch (Exception ex) {
                setStatus(skillStatus, ex.getMessage(), RED);
            }
        });

        VBox leftPanel = new VBox(12,
            leftTitle, skillScroll,
            separator(),
            addTitle, skillNameF, skillDescF,
            skillStatus, addSkillBtn
        );
        leftPanel.setPadding(new Insets(18));
        leftPanel.setPrefWidth(310);
        leftPanel.setStyle(card());

        // ══════════════════════════════════════════════════════════════
        //  RIGHT PANEL
        // ══════════════════════════════════════════════════════════════
        Label rightTitle = new Label("Topics");
        rightTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        rightTitle.setTextFill(Color.web(ACCENT));

        Label rightHint = new Label("← Select a skill to see its topics");
        rightHint.setFont(Font.font("Arial", 12));
        rightHint.setTextFill(Color.web(TEXT_MUTED));

        topicBox = new VBox(6);
        topicBox.setPadding(new Insets(4));
        topicBox.getChildren().add(rightHint);

        ScrollPane topicScroll = new ScrollPane(topicBox);
        topicScroll.setPrefHeight(180);
        topicScroll.setFitToWidth(true);
        topicScroll.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;"
        );

        Label addTopicTitle = new Label("Add Topic to Selected Skill");
        addTopicTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        addTopicTitle.setTextFill(Color.web(TEXT_MUTED));

        TextField topicNameF = darkField("Topic name  (e.g. Variables)");

        Label topicStatus = new Label("");
        topicStatus.setFont(Font.font("Arial", 12));
        topicStatus.setMinHeight(16);

        Button addTopicBtn = solidButton("+ Add Topic", ACCENT);
        addTopicBtn.setMaxWidth(Double.MAX_VALUE);

        addTopicBtn.setOnAction(e -> {
            if (selectedSkill == null) {
                setStatus(topicStatus, "Select a skill first.", RED);
                return;
            }
            String tn = topicNameF.getText().trim();
            if (tn.isEmpty()) {
                setStatus(topicStatus, "Topic name is required.", RED);
                return;
            }
            try {
                Topic t = new Topic(0, tn);
                selectedSkill.addTopic(t);

                // Save to database
                DBHelper.saveTopic(t, selectedSkill.getId());

                topicNameF.clear();
                setStatus(topicStatus, "Topic added!", GREEN);
                refreshTopicList();
                refreshSkillList();
            } catch (Exception ex) {
                setStatus(topicStatus, ex.getMessage(), RED);
            }
        });

        VBox rightPanel = new VBox(12,
            rightTitle, topicScroll,
            separator(),
            addTopicTitle, topicNameF,
            topicStatus, addTopicBtn
        );
        rightPanel.setPadding(new Insets(18));
        rightPanel.setPrefWidth(310);
        rightPanel.setStyle(card());

        HBox panels = new HBox(16, leftPanel, rightPanel);
        panels.setAlignment(Pos.TOP_CENTER);

        // ── Back button ────────────────────────────────────────────────
        Button backBtn = outlineButton("← Back to Dashboard", RED);
        backBtn.setOnAction(e ->
            SceneManager.switchScene(new DashboardScreen().getScene()));

        // ── Root ───────────────────────────────────────────────────────
        VBox root = new VBox(16,
            new VBox(4, title, sub),
            panels,
            backBtn
        );
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: " + BG + ";");

        scene = new Scene(root, 750, 600);
    }

    // ── Refresh helpers ────────────────────────────────────────────────
    private void refreshSkillList() {
        skillListBox.getChildren().clear();
        List<Skill> skills = App.skillManager.getAllSkills();
        if (skills.isEmpty()) {
            Label none = new Label("No skills yet.");
            none.setTextFill(Color.web(TEXT_MUTED));
            skillListBox.getChildren().add(none);
            return;
        }
        for (Skill s : skills) {
            double pct = s.calculateProgress();
            Button b = new Button(
                s.getName() + "   " +
                String.format("%.0f%%", pct) + "  ·  " + s.getStatus()
            );
            b.setMaxWidth(Double.MAX_VALUE);
            boolean isSelected = selectedSkill != null &&
                                 selectedSkill.getId() == s.getId();
            b.setStyle(
                "-fx-background-color: " + (isSelected ? "#1F3A5F" : "#0D1117") + ";" +
                "-fx-border-color: "     + (isSelected ? ACCENT     : BORDER   ) + ";" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: "        + (isSelected ? ACCENT : TEXT) + ";" +
                "-fx-font-size: 12;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 8 12 8 12;"
            );
            b.setOnAction(e -> {
                selectedSkill = s;
                refreshSkillList();
                refreshTopicList();
            });
            skillListBox.getChildren().add(b);
        }
    }

    private void refreshTopicList() {
        topicBox.getChildren().clear();
        if (selectedSkill == null) return;

        Label header = new Label(selectedSkill.getName() + " — Topics");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        header.setTextFill(Color.web(ACCENT));
        topicBox.getChildren().add(header);

        List<Topic> topics = selectedSkill.getTopics();
        if (topics.isEmpty()) {
            Label none = new Label("No topics yet. Add one below.");
            none.setTextFill(Color.web(TEXT_MUTED));
            none.setFont(Font.font("Arial", 12));
            topicBox.getChildren().add(none);
            return;
        }
        for (Topic t : topics) {
            CheckBox cb = new CheckBox(t.getTopicName());
            cb.setSelected(t.isComplete());
            cb.setFont(Font.font("Arial", 13));
            cb.setStyle("-fx-text-fill: " + TEXT + ";");
            cb.setOnAction(e -> {
                t.setComplete(cb.isSelected());

                // Update in database
                try {
                    DBHelper.updateTopic(t);
                } catch (SQLException ex) {
                    System.out.println("Topic update error: " + ex.getMessage());
                }

                refreshTopicList();
                refreshSkillList();
            });

            HBox row = new HBox(cb);
            row.setPadding(new Insets(8, 12, 8, 12));
            row.setStyle(
                "-fx-background-color: " + (t.isComplete() ? "#0F2A1A" : "#0D1117") + ";" +
                "-fx-border-color: "     + (t.isComplete() ?  GREEN    : BORDER    ) + ";" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;"
            );
            topicBox.getChildren().add(row);
        }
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
            "-fx-padding: 9 18 9 18;"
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

    private String card() {
        return "-fx-background-color: " + CARD + ";" +
               "-fx-border-color: "     + BORDER + ";" +
               "-fx-border-radius: 12;" +
               "-fx-background-radius: 12;";
    }

    private Separator separator() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color: #30363D;");
        return s;
    }

    private void setStatus(Label l, String msg, String color) {
        l.setText(msg);
        l.setTextFill(Color.web(color));
    }

    public Scene getScene() { return scene; }
}