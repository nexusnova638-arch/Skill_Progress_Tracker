package skilltracker;

import java.sql.*;
import java.time.LocalDate;

// DBHelper handles all database operations in one place.
// Every screen calls this class to save or load data.

public class DBHelper {

    private static Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── USER ──────────────────────────────────────────────────────────

    // Save a new user to the database
    public static void registerUser(User user, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, created_at) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, user.getName());
        ps.setString(2, user.getEmail());
        ps.setString(3, passwordHash);
        ps.setDate(4, Date.valueOf(LocalDate.now()));
        ps.executeUpdate();

        // Get the auto-generated ID back
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) user.setId(rs.getInt(1));
    }

    // Find a user by username — returns null if not found
    public static User loginUser(String username, String passwordHash) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, passwordHash);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            User u = new User(rs.getInt("id"), rs.getString("username"), rs.getString("email"));
            return u;
        }
        return null;
    }

    // ── SKILL ─────────────────────────────────────────────────────────

    public static void saveSkill(Skill skill, int userId) throws SQLException {
        String sql = "INSERT INTO skills (user_id, name, description, created_at) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, userId);
        ps.setString(2, skill.getName());
        ps.setString(3, skill.getDescription());
        ps.setDate(4, Date.valueOf(LocalDate.now()));
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) skill.setId(rs.getInt(1));
    }

    public static void loadSkills(int userId) throws SQLException {
        String sql = "SELECT * FROM skills WHERE user_id = ?";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Skill s = new Skill(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description")
            );
            App.skillManager.addSkill(s);
            loadTopics(s); // load topics for each skill
        }
    }

    // ── TOPIC ─────────────────────────────────────────────────────────

    public static void saveTopic(Topic topic, int skillId) throws SQLException {
        String sql = "INSERT INTO topics (skill_id, topic_name, is_complete, created_at) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, skillId);
        ps.setString(2, topic.getTopicName());
        ps.setBoolean(3, topic.isComplete());
        ps.setDate(4, Date.valueOf(LocalDate.now()));
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) topic.setId(rs.getInt(1));
    }

    public static void updateTopic(Topic topic) throws SQLException {
        String sql = "UPDATE topics SET is_complete = ?, completion_date = ? WHERE id = ?";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setBoolean(1, topic.isComplete());
        ps.setDate(2, topic.isComplete() ? Date.valueOf(LocalDate.now()) : null);
        ps.setInt(3, topic.getId());
        ps.executeUpdate();
    }

    public static void loadTopics(Skill skill) throws SQLException {
        String sql = "SELECT * FROM topics WHERE skill_id = ?";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setInt(1, skill.getId());
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Topic t = new Topic(rs.getInt("id"), rs.getString("topic_name"));
            if (rs.getBoolean("is_complete")) t.markComplete();
            skill.addTopic(t);
        }
    }

    // ── SESSION ───────────────────────────────────────────────────────

    public static void saveSession(Session session, int userId) throws SQLException {
        String sql = "INSERT INTO sessions (user_id, skill_id, duration_minutes, date) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setInt(1, userId);
        ps.setInt(2, session.getSkillId());
        ps.setInt(3, session.getDurationMinutes());
        ps.setDate(4, Date.valueOf(LocalDate.now()));
        ps.executeUpdate();
    }

    public static void loadSessions(int userId) throws SQLException {
        String sql = "SELECT * FROM sessions WHERE user_id = ?";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        int i = 1;
        while (rs.next()) {
            Session s = new Session(
                i++,
                rs.getInt("skill_id"),
                rs.getInt("duration_minutes")
            );
            App.sessionManager.recordSession(s);
        }
    }
}