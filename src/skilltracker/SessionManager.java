package skilltracker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SessionManager {

    private List<Session> sessions = new ArrayList<>();

    public void recordSession(Session s) {
        if (!s.validate()) {
            throw new IllegalArgumentException("Invalid session data.");
        }
        sessions.add(s);
    }

    // Average study time across all sessions
    public double calculateAverage() {
        if (sessions.isEmpty()) return 0.0;
        int total = 0;
        for (Session s : sessions) {
            total += s.getDurationMinutes();
        }
        return (double) total / sessions.size();
    }


    public int getConsistencyScore() {
        LocalDate weekAgo = LocalDate.now().minusDays(7);
        int count = 0;
        for (Session s : sessions) {
            if (s.getDate().isAfter(weekAgo)) count++;
        }
        return count;
    }

    public List<Session> getSessionsForSkill(int skillId) {
        List<Session> result = new ArrayList<>();
        for (Session s : sessions) {
            if (s.getSkillId() == skillId) result.add(s);
        }
        return result;
    }
}