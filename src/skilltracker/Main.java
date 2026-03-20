package skilltracker;

public class Main {

    public static void main(String[] args) {

        // Create a user
        User user = new User(1, "Yashwant", "yashwant@email.com");
        user.setPassword("secure123");
        System.out.println(user.generateReport());

        // Create a skill
        Skill java = new Skill(1, "Java Programming", "Core Java concepts");

        // Add topics to the skill
        Topic t1 = new Topic(1, "Variables and Data Types");
        Topic t2 = new Topic(2, "OOP Principles");
        Topic t3 = new Topic(3, "Exception Handling");

        java.addTopic(t1);
        java.addTopic(t2);
        java.addTopic(t3);

        // Mark some topics complete
        t1.markComplete();
        t2.markComplete();

        System.out.println(java.generateReport());  // 66.7% In Progress

        // Record sessions
        SessionManager sm = new SessionManager();
        sm.recordSession(new Session(1, 1, 45));
        sm.recordSession(new Session(2, 1, 60));
        System.out.println("Average session: " + sm.calculateAverage() + " mins");

        // Dashboard
        Dashboard dash = new Dashboard();
        dash.addTrackable(java);
        dash.addTrackable(t3);
        dash.displaySummary();

        System.out.println("Overall Progress: " + dash.getOverallProgress() + "%");
    }
}