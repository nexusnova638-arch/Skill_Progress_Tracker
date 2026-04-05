package skilltracker;

import java.time.LocalDate;

public class User extends BaseEntity implements Reportable {
	public void setId(int id) {
	    this.id = id;
	}
    // private = only THIS class can touch these directly
    private String name;
    private String email;
    private String passwordHash;

    // Constructor — called when you do: new User(1, "Yashwant", "y@email.com")
    public User(int id, String name, String email) {
        this.id        = id;
        setName(name);     // setter so validation runs
        setEmail(email);
        this.createdAt = LocalDate.now();
    }

    // --- Getters ---
    public String getName()  { return name;  }
    public String getEmail() { return email; }

    // --- Setters with validation ---
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        this.email = email.toLowerCase();
    }

    public void setPassword(String plainText) {
        if (plainText == null || plainText.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        this.passwordHash = Integer.toHexString(plainText.hashCode());
    }
    
    public boolean checkPassword(String plainText) {
        return this.passwordHash.equals(Integer.toHexString(plainText.hashCode()));
    }

    // validate() is required because BaseEntity made it abstract
    @Override
    public boolean validate() {
        return name != null && email != null && passwordHash != null;
    }

    // generateReport() is required because we intend to implement Reportable Class
    @Override
    public String generateReport() {
        return "User: " + name + " | Email: " + email + " | Joined: " + createdAt;
    }
}