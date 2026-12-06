package oes.dao.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import oes.dao.AttemptDAO;
import oes.model.ExamAttempt;

/** Demo-mode attempt store: kept in memory until the app closes. */
public class InMemoryAttemptDAO implements AttemptDAO {

    private final List<ExamAttempt> attempts = new ArrayList<ExamAttempt>();
    private int nextId = 101;

    /** Every attempt, for the demo-mode reports. */
    public synchronized List<ExamAttempt> findAll() {
        return new ArrayList<ExamAttempt>(attempts);
    }

    @Override
    public synchronized ExamAttempt save(ExamAttempt attempt) {
        ExamAttempt stored = attempt.withIdAndTime(nextId++, LocalDateTime.now());
        attempts.add(stored);
        return stored;
    }

    @Override
    public synchronized List<ExamAttempt> findByStudent(int studentId) {
        List<ExamAttempt> mine = new ArrayList<ExamAttempt>();
        for (ExamAttempt a : attempts) {
            if (a.getStudentId() == studentId) {
                mine.add(a);
            }
        }
        return mine;
    }
}
