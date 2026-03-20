package skilltracker;


public interface Trackable {

    double calculateProgress(); // returns a number like 75.0 (means 75%)

    String getStatus();         // returns words like "In Progress" or "Completed"
}