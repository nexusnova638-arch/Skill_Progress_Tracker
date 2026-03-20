package skilltracker;

import java.time.LocalDate;

public class Session extends BaseEntity {

    private int       skillId;
    private int       durationMinutes;
    private LocalDate date;

    public Session(int id, int skillId, int durationMinutes) {
        this.id        = id;
        this.skillId   = skillId;
        setDuration(durationMinutes);
        this.date      = LocalDate.now();
        this.createdAt = this.date;
    }

    // --- Getters ---
    public int       getSkillId()         { return skillId; }
    public int       getDurationMinutes() { return durationMinutes; }
    public LocalDate getDate()            { return date; }

    // Setter with validation
    public void setDuration(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("Duration must be a positive value.");
        }
        this.durationMinutes = minutes;
    }

    @Override
    public boolean validate() {
        return durationMinutes > 0 && skillId > 0;
    }
}