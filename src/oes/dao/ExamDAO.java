package oes.dao;

import oes.model.Exam;
import oes.model.Question;
import java.util.List;
import java.util.Optional;

public interface ExamDAO {
    void createExam(Exam exam);
    Optional<Exam> getExamById(String examId);
    List<Exam> getAllExams();
    List<Exam> getExamsByFaculty(String facultyId);
    void updateExamStatus(String examId, String status);
    void deleteExam(String examId);
    
    void addQuestionToExam(String examId, Question question);

    /** Adds many questions at once (an Excel upload): all of them are saved, or none. */
    void addQuestionsToExam(String examId, List<Question> questions);
    List<Question> getQuestionsForExam(String examId);
}