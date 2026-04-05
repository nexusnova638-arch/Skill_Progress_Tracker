	package skilltracker;

import java.util.ArrayList;  //ArrayList is the concrete implementation of the List interface
import java.util.List;

public class Dashboard {

    private List<Trackable> trackables = new ArrayList<>();  
    //List<Trackable> means the list can hold any object that implements the Trackable interface

    public void addTrackable(Trackable t) {
        trackables.add(t);
    }//Adds any Trackable object to the list

    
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
    /*
     * First checks if the list is empty to avoid dividing by zero,
     * Loops all items, adds up progress percentages,
     * Divides by total number of items to get the average
     * */
    public double getOverallProgress() {
        if (trackables.isEmpty()) return 0.0;
        double total = 0;
        for (Trackable t : trackables) {
            total += t.calculateProgress();
        }
        return total / trackables.size();
    }
}