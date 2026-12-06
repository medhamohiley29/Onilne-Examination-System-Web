package oes.model;

/** A student as listed in a class roster or the admin's student list. classId is 0 when not in a class. */
public class ClassStudent {

    private final int userId;
    private final String fullName;
    private final String username;
    private final String rollNo;
    private final String email;
    private final int classId;
    private final String className;

    public ClassStudent(int userId, String fullName, String username, String rollNo, String email,
                        int classId, String className) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.rollNo = rollNo;
        this.email = email;
        this.classId = classId;
        this.className = className == null ? "" : className;
    }

    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getRollNo() { return rollNo; }
    public String getEmail() { return email; }
    public int getClassId() { return classId; }
    public String getClassName() { return className; }
}
