package oes.model;

/** Base class for every account. Maps to the users table of the 3NF schema. */
public abstract class User {

    private final int userId;
    private final String username;
    private final String passwordHash;
    private final String fullName;
    private final String email;

    protected User(int userId, String username, String passwordHash, String fullName, String email) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
    }

    public abstract Role getRole();

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return fullName + " (" + username + ", " + getRole() + ")";
    }
}
