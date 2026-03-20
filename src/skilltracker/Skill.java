package skilltracker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Skill extends ProgressTracker implements Reportable {

    private List<Topic>   topics   = new ArrayList<>();
    private List<Session> sessions = new ArrayList<>();

    public Skill(int id, String name, String description) {
        this.id          = id;
        setName(name);        // uses the validated setter from ProgressTracker
        this.description = description;
        this.createdAt   = LocalDate.now();
    }

    // Add a topic to this skill
    public void addTopic(Topic t) {
        topics.add(t);
    }

    public List<Topic> getTopics() {
        return topics;
    }

    // Counts how many topics are complete, divides by total
    @Override
    public double calculateProgress() {
        if (topics.isEmpty()) return 0.0;
        long done = 0;
        for (Topic t : topics) {
            if (t.isComplete()) done++;
        }
        return (done * 100.0) / topics.size();
    }

    @Override
    public String getStatus() {
        double p = calculateProgress();
        if (p == 0)   return "Not Started";
        if (p < 100)  return "In Progress";
        return "Completed";
    }

    @Override
    public boolean validate() {
        return name != null && !name.isBlank();
    }

    @Override
    public String generateReport() {
        return "Skill: " + name +
               " | Progress: " + String.format("%.1f", calculateProgress()) + "%" +
               " | Status: " + getStatus();
    }
}