package oes.model;

/** A class (section) of students, e.g. CSE-A in semester 5. Maps to the classes table. */
public class SchoolClass {

    private final int classId;
    private final String name;
    private final String department;
    private final String semester;
    private final int studentCount;

    public SchoolClass(int classId, String name, String department, String semester, int studentCount) {
        this.classId = classId;
        this.name = name;
        this.department = department;
        this.semester = semester;
        this.studentCount = studentCount;
    }

    public int getClassId() { return classId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getSemester() { return semester; }
    public int getStudentCount() { return studentCount; }

    /** "CSE-A (Sem 5)", for drop-downs. */
    public String getLabel() {
        return name + " (Sem " + semester + ")";
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
