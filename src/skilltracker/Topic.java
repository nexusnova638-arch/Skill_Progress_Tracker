package skilltracker;

import java.time.LocalDate;

public class Topic extends BaseEntity implements Trackable {

    private String    topicName;
    private boolean   isComplete;
    private LocalDate completionDate;

    public Topic(int id, String topicName) {
        this.id         = id;
        this.topicName  = topicName;
        this.isComplete = false;
        this.createdAt  = LocalDate.now();
    }

    // --- Getter ---
    public String  getTopicName() { return topicName; }
    public boolean isComplete()   { return isComplete; }

    // Marks this topic as done
    public void markComplete() {
        this.isComplete     = true;
        this.completionDate = LocalDate.now();
    }
    public void setComplete(boolean value) {
        this.isComplete = value;
        this.completionDate = value ? java.time.LocalDate.now() : null;
    }

    // Progress: either 0% or 100%
    @Override
    public double calculateProgress() {
        return isComplete ? 100.0 : 0.0;
    }

    @Override
    public String getStatus() {
        return isComplete ? "Complete" : "Incomplete";
    }

    @Override
    public boolean validate() {
        return topicName != null && !topicName.isBlank();
    }
}