package skilltracker;

import java.time.LocalDate;


public abstract class BaseEntity {

    protected int id;               
    protected LocalDate createdAt;   

    public abstract boolean validate();

    // Getters so other classes can READ these values
    public int getId() {
        return id;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + "]";
    }
}