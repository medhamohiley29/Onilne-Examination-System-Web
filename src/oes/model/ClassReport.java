package oes.model;

/** How one class is doing: its size, how many attempts its students made, average and pass rate. */
public class ClassReport {

    private final int classId;
    private final String className;
    private final String department;
    private final String semester;
    private final int students;
    private final int attempts;
    private final double average;
    private final int passed;

    public ClassReport(int classId, String className, String department, String semester,
                       int students, int attempts, double average, int passed) {
        this.classId = classId;
        this.className = className;
        this.department = department;
        this.semester = semester;
        this.students = students;
        this.attempts = attempts;
        this.average = average;
        this.passed = passed;
    }

    public int getClassId() { return classId; }
    public String getClassName() { return className; }
    public String getDepartment() { return department; }
    public String getSemester() { return semester; }
    public int getStudents() { return students; }
    public int getAttempts() { return attempts; }
    public double getAverage() { return average; }
    public int getPassed() { return passed; }

    public String getAverageLabel() { return attempts == 0 ? "-" : ExamReport.percent(average); }
    public String getPassRateLabel() { return attempts == 0 ? "-" : ExamReport.percent(passed * 100.0 / attempts); }
}
