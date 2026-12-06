package oes.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Exam implements Serializable {
    private static final long serialVersionUID = 1L;

    private String examId;
    private String title;
    private String subject;
    private int durationMinutes;
    private int totalMarks;
    private String createdByFacultyId;
    private String status; // "DRAFT", "ACTIVE", "CLOSED"
    private List<Question> questions;

    public Exam() {
        this.questions = new ArrayList<>();
        this.status = "ACTIVE";
    }

    public Exam(String examId, String title, String subject, int durationMinutes, int totalMarks, String createdByFacultyId) {
        this.examId = examId;
        this.title = title;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.totalMarks = totalMarks;
        this.createdByFacultyId = createdByFacultyId;
        this.status = "ACTIVE";
        this.questions = new ArrayList<>();
    }

    public String getExamId() { return examId; }
    public void setExamId(String examId) { this.examId = examId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }

    public String getCreatedByFacultyId() { return createdByFacultyId; }
    public void setCreatedByFacultyId(String createdByFacultyId) { this.createdByFacultyId = createdByFacultyId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    public void addQuestion(Question question) {
        this.questions.add(question);
    }

    @Override
    public String toString() {
        return examId + " - " + title + " (" + subject + ")";
    }
}