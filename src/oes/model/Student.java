package oes.model;

/**
 * Student account. Roll number is the student-specific detail (students table);
 * phone, department and semester are optional details edited on the Settings screen.
 */
public class Student extends User {

    private final String rollNo;
    private final String phone;
    private final String department;
    private final String semester;

    public Student(int userId, String username, String passwordHash,
                   String fullName, String email, String rollNo) {
        this(userId, username, passwordHash, fullName, email, rollNo, "", "", "");
    }

    public Student(int userId, String username, String passwordHash, String fullName, String email,
                   String rollNo, String phone, String department, String semester) {
        super(userId, username, passwordHash, fullName, email);
        this.rollNo = rollNo;
        this.phone = phone == null ? "" : phone;
        this.department = department == null ? "" : department;
        this.semester = semester == null ? "" : semester;
    }

    public String getRollNo() { return rollNo; }
    public String getPhone() { return phone; }
    public String getDepartment() { return department; }
    public String getSemester() { return semester; }

    @Override
    public Role getRole() { return Role.STUDENT; }
}
