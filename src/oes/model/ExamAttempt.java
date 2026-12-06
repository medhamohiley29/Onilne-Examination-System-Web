package oes.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * One submitted exam: who took it, the score and the result. Maps to the exam_attempts table.
 * examId is null when the exam has since been deleted; examTitle is kept as a copy for history.
 */
public class ExamAttempt {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    private final int attemptId;
    private final int studentId;
    private final String examId;
    private final String examTitle;
    private final int score;
    private final int totalMarks;
    private final double percentage;
    private final String result;            // "PASSED" or "FAILED"
    private final AttemptStatus submission; // SUBMITTED or AUTO_SUBMITTED (time ran out)
    private final LocalDateTime attemptedAt;

    public ExamAttempt(int attemptId, int studentId, String examId, String examTitle, int score, int totalMarks,
                       double percentage, String result, AttemptStatus submission, LocalDateTime attemptedAt) {
        this.attemptId = attemptId;
        this.studentId = studentId;
        this.examId = examId;
        this.examTitle = examTitle;
        this.score = score;
        this.totalMarks = totalMarks;
        this.percentage = percentage;
        this.result = result;
        this.submission = submission;
        this.attemptedAt = attemptedAt;
    }

    /** Same attempt with the id and time the data tier assigned. */
    public ExamAttempt withIdAndTime(int newId, LocalDateTime time) {
        return new ExamAttempt(newId, studentId, examId, examTitle, score, totalMarks,
                percentage, result, submission, time);
    }

    public int getAttemptId() { return attemptId; }
    /** "ATT-101", or "Not saved" for a result the database could not store. */
    public String getDisplayId() { return attemptId > 0 ? "ATT-" + attemptId : "Not saved"; }
    public int getStudentId() { return studentId; }
    public String getExamId() { return examId; }
    public String getExamTitle() { return examTitle; }
    public int getScore() { return score; }
    public int getTotalMarks() { return totalMarks; }
    public double getPercentage() { return percentage; }
    public String getResult() { return result; }
    public AttemptStatus getSubmission() { return submission; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }

    /** "07 Nov 2026", for the results table. */
    public String getDateLabel() {
        return attemptedAt == null ? "" : attemptedAt.format(DATE);
    }

    /** "07 Nov 2026, 02:30 PM", for the details view. */
    public String getDateTimeLabel() {
        return attemptedAt == null ? "" : attemptedAt.format(DATE_TIME);
    }

    /** "75.0%", the same for every visitor whatever their browser's language. */
    public String getPercentageLabel() {
        return String.format(Locale.ENGLISH, "%.1f%%", percentage);
    }

    public boolean isAutoSubmitted() {
        return submission == AttemptStatus.AUTO_SUBMITTED;
    }

    public boolean isPassed() {
        return "PASSED".equalsIgnoreCase(result);
    }
}
