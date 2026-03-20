package skilltracker;

public abstract class ProgressTracker extends BaseEntity implements Trackable {

    protected String name;
    protected String description;

    // Getter
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    // Validated setter — rejects blank names
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        this.name = name;
    }

    // Still abstract — Skill will provide the actual logic
    @Override
    public abstract double calculateProgress();

    @Override
    public abstract String getStatus();
}