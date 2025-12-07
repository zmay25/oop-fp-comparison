package model;

/**
 * User model for validation pipeline testing.
 * Immutable record for FP compatibility.
 */
public record User(String email, String password, int age, String username) {
    
    public User(String email, String password, int age) {
        this(email, password, age, "defaultUser");
    }
    
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public int getAge() { return age; }
    public String getUsername() { return username; }
}
