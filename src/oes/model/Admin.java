package oes.model;

/** Administrator account. Shares the Faculty/Admin dashboard. */
public class Admin extends User {

    public Admin(int userId, String username, String passwordHash, String fullName, String email) {
        super(userId, username, passwordHash, fullName, email);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }
}
