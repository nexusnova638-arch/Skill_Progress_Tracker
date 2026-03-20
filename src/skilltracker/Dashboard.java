package skilltracker;

import java.util.ArrayList;
import java.util.List;

public class Dashboard {

    private List<Trackable> trackables = new ArrayList<>();

    public void addTrackable(Trackable t) {
        trackables.add(t);
    }

    // Prints a summary for every skill or topic in the list
    public void displaySummary() {
        System.out.println("===== PROGRESS DASHBOARD =====");
        for (Trackable t : trackables) {
            System.out.printf("%-20s  Progress: %5.1f%%  Status: %s%n",
                t.getClass().getSimpleName(),
                t.calculateProgress(),
                t.getStatus());
        }
    }

    // Overall average progress across everything
    public double getOverallProgress() {
        if (trackables.isEmpty()) return 0.0;
        double total = 0;
        for (Trackable t : trackables) {
            total += t.calculateProgress();
        }
        return total / trackables.size();
    }
}