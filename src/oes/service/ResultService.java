package oes.service;

import java.util.List;

import oes.dao.AttemptDAO;
import oes.dao.DAOFactory;
import oes.model.AttemptStatus;
import oes.model.ExamAttempt;
import oes.model.Question;

/**
 * Business-tier logic for exam results: marks a finished exam on the server,
 * records the attempt and reads a student's history.
 */
public class ResultService {

    public static final double PASS_PERCENTAGE = 40.0;

    private final AttemptDAO attemptDAO;

    public ResultService() {
        this(DAOFactory.getAttemptDAO());
    }

    public ResultService(AttemptDAO attemptDAO) {
        this.attemptDAO = attemptDAO;
    }

    /**
     * Marks the answers and saves the attempt. The percentage is out of the marks of the
     * questions actually asked, so a full score is always 100% whatever "total marks" the
     * exam was announced with. answers[i] is "A".."D", or null when question i was skipped.
     */
    public ExamAttempt gradeAndRecord(int studentId, String examId, String examTitle, List<Question> questions,
                                      String[] answers, AttemptStatus submission) {
        int earned = 0;
        int available = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int marks = q.getMarks() > 0 ? q.getMarks() : 1;
            available += marks;
            if (q.getCorrectOption() != null && q.getCorrectOption().equalsIgnoreCase(answers[i])) {
                earned += marks;
            }
        }
        double percentage = available > 0 ? (double) earned / available * 100.0 : 0.0;
        String result = percentage >= PASS_PERCENTAGE ? "PASSED" : "FAILED";
        return attemptDAO.save(new ExamAttempt(0, studentId, examId, examTitle, earned, available,
                percentage, result, submission == null ? AttemptStatus.SUBMITTED : submission, null));
    }

    public List<ExamAttempt> getAttempts(int studentId) {
        return attemptDAO.findByStudent(studentId);
    }

    /** A student's own attempt by id, or null: other students' attempts are never returned. */
    public ExamAttempt getAttempt(int studentId, int attemptId) {
        for (ExamAttempt a : getAttempts(studentId)) {
            if (a.getAttemptId() == attemptId) {
                return a;
            }
        }
        return null;
    }
}
