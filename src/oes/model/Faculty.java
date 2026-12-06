package oes.model;

/** Faculty account: creates courses, exams and questions. */
public class Faculty extends User {

    private final String department;

    public Faculty(int userId, String username, String passwordHash,
                   String fullName, String email, String department) {
        super(userId, username, passwordHash, fullName, email);
        this.department = department;
    }

    public String getDepartment() { return department; }

    @Override
    public Role getRole() { return Role.FACULTY; }
}
