package oes.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One student's attempt as shown in an exam report, with their roll number and class. */
public class ReportAttempt {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    private final int attemptId;
    private final String studentName;
    private final String rollNo;
    private final String className;
    private final int score;
    private final int totalMarks;
    private final double percentage;
    private final String result;
    private final boolean autoSubmitted;
    private final LocalDateTime attemptedAt;

    public ReportAttempt(int attemptId, String studentName, String rollNo, String className, int score,
                         int totalMarks, double percentage, String result, boolean autoSubmitted,
                         LocalDateTime attemptedAt) {
        this.attemptId = attemptId;
        this.studentName = studentName;
        this.rollNo = rollNo == null ? "" : rollNo;
        this.className = className == null ? "" : className;
        this.score = score;
        this.totalMarks = totalMarks;
        this.percentage = percentage;
        this.result = result;
        this.autoSubmitted = autoSubmitted;
        this.attemptedAt = attemptedAt;
    }

    public int getAttemptId() { return attemptId; }
    public String getStudentName() { return studentName; }
    public String getRollNo() { return rollNo; }
    public String getClassName() { return className; }
    public int getScore() { return score; }
    public int getTotalMarks() { return totalMarks; }
    public double getPercentage() { return percentage; }
    public String getResult() { return result; }
    public boolean isAutoSubmitted() { return autoSubmitted; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
    public boolean isPassed() { return "PASSED".equalsIgnoreCase(result); }
    public String getPercentageLabel() { return ExamReport.percent(percentage); }
    public String getDateTimeLabel() { return attemptedAt == null ? "" : attemptedAt.format(DATE_TIME); }
}
