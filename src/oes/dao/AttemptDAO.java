package oes.dao;

import java.util.List;

import oes.model.ExamAttempt;

/** Data-tier contract for exam attempts (results history). */
public interface AttemptDAO {

    /** Stores the attempt and returns it with its new id and timestamp. */
    ExamAttempt save(ExamAttempt attempt);

    /** All attempts of one student, oldest first. */
    List<ExamAttempt> findByStudent(int studentId);
}
