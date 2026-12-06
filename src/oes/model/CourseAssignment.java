package oes.model;

/** One course: a faculty member teaching a subject to a class. Maps to course_assignments. */
public class CourseAssignment {

    private final int assignmentId;
    private final int facultyId;
    private final String facultyName;
    private final int classId;
    private final String className;
    private final String department;
    private final String semester;
    private final String subject;
    private final int studentCount;

    public CourseAssignment(int assignmentId, int facultyId, String facultyName, int classId, String className,
                            String department, String semester, String subject, int studentCount) {
        this.assignmentId = assignmentId;
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.classId = classId;
        this.className = className;
        this.department = department;
        this.semester = semester;
        this.subject = subject;
        this.studentCount = studentCount;
    }

    public int getAssignmentId() { return assignmentId; }
    public int getFacultyId() { return facultyId; }
    public String getFacultyName() { return facultyName; }
    public int getClassId() { return classId; }
    public String getClassName() { return className; }
    public String getDepartment() { return department; }
    public String getSemester() { return semester; }
    public String getSubject() { return subject; }
    public int getStudentCount() { return studentCount; }
}
