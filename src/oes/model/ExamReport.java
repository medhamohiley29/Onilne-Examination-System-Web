package oes.model;

import java.util.Locale;

/**
 * Results summary for one exam: how many attempts, average / highest / lowest percentage,
 * pass rate, and how many scores fall in each band (0-39, 40-59, 60-79, 80-100).
 */
public class ExamReport {

    public static final String[] BAND_LABELS = { "0-39%", "40-59%", "60-79%", "80-100%" };

    private final String examId;
    private final String title;
    private final String subject;
    private final int attempts;
    private final int students;
    private final double average;
    private final double highest;
    private final double lowest;
    private final int passed;
    private final int[] bands;

    public ExamReport(String examId, String title, String subject, int attempts, int students,
                      double average, double highest, double lowest, int passed, int[] bands) {
        this.examId = examId;
        this.title = title;
        this.subject = subject;
        this.attempts = attempts;
        this.students = students;
        this.average = average;
        this.highest = highest;
        this.lowest = lowest;
        this.passed = passed;
        this.bands = bands.clone();
    }

    /** An exam nobody has attempted yet. */
    public static ExamReport empty(String examId, String title, String subject) {
        return new ExamReport(examId, title, subject, 0, 0, 0, 0, 0, 0, new int[4]);
    }

    public String getExamId() { return examId; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public int getAttempts() { return attempts; }
    public int getStudents() { return students; }
    public double getAverage() { return average; }
    public double getHighest() { return highest; }
    public double getLowest() { return lowest; }
    public int getPassed() { return passed; }
    public int getFailed() { return attempts - passed; }
    public int[] getBands() { return bands.clone(); }

    public double getPassRate() {
        return attempts == 0 ? 0 : passed * 100.0 / attempts;
    }

    public String getAverageLabel() { return attempts == 0 ? "-" : percent(average); }
    public String getHighestLabel() { return attempts == 0 ? "-" : percent(highest); }
    public String getLowestLabel() { return attempts == 0 ? "-" : percent(lowest); }
    public String getPassRateLabel() { return attempts == 0 ? "-" : percent(getPassRate()); }

    /** The largest band count (at least 1), used to scale the distribution bars. */
    public int getBandMax() {
        int max = 1;
        for (int b : bands) {
            max = Math.max(max, b);
        }
        return max;
    }

    static String percent(double value) {
        return String.format(Locale.ENGLISH, "%.1f%%", value);
    }
}
