package oes.dao.impl;

import oes.dao.ExamDAO;
import oes.model.Exam;
import oes.model.Question;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryExamDAO implements ExamDAO {

    private static InMemoryExamDAO instance;
    private final Map<String, Exam> examStorage = new ConcurrentHashMap<>();
    private final java.util.concurrent.atomic.AtomicInteger nextExamNumber = new java.util.concurrent.atomic.AtomicInteger(102);

    private InMemoryExamDAO() {
        // Pre-seed an initial sample exam
        Exam sampleExam = new Exam("EX-101", "Java Fundamentals Test", "Java Programming", 45, 50, "2");
        sampleExam.addQuestion(new Question(1, "EX-101", "Which keyword is used to inherit a class in Java?",
                "implements", "extends", "inherits", "instanceof", "B", 25));
        sampleExam.addQuestion(new Question(2, "EX-101", "What is the default value of a boolean variable in Java?",
                "true", "false", "0", "null", "B", 25));
        examStorage.put(sampleExam.getExamId(), sampleExam);
    }

    public static synchronized InMemoryExamDAO getInstance() {
        if (instance == null) {
            instance = new InMemoryExamDAO();
        }
        return instance;
    }

    @Override
    public void createExam(Exam exam) {
        if (exam.getExamId() == null || exam.getExamId().trim().isEmpty()) {
            exam.setExamId("EX-" + nextExamNumber.getAndIncrement());   // counter, so ids never repeat after a delete
        }
        examStorage.put(exam.getExamId(), exam);
    }

    @Override
    public Optional<Exam> getExamById(String examId) {
        return Optional.ofNullable(examStorage.get(examId));
    }

    @Override
    public List<Exam> getAllExams() {
        return new ArrayList<>(examStorage.values());
    }

    @Override
    public List<Exam> getExamsByFaculty(String facultyId) {
        return examStorage.values().stream()
                .filter(exam -> exam.getCreatedByFacultyId() != null && exam.getCreatedByFacultyId().equals(facultyId))
                .collect(Collectors.toList());
    }

    @Override
    public void updateExamStatus(String examId, String status) {
        Exam exam = examStorage.get(examId);
        if (exam != null) {
            exam.setStatus(status);
        }
    }

    @Override
    public void deleteExam(String examId) {
        examStorage.remove(examId);
    }

    @Override
    public void addQuestionToExam(String examId, Question question) {
        Exam exam = examStorage.get(examId);
        if (exam != null) {
            if (question.getQuestionId() <= 0) {
                question.setQuestionId(exam.getQuestions().size() + 1);
            }
            exam.addQuestion(question);
        }
    }

    @Override
    public void addQuestionsToExam(String examId, List<Question> questions) {
        for (Question q : questions) {
            addQuestionToExam(examId, q);
        }
    }

    @Override
    public List<Question> getQuestionsForExam(String examId) {
        Exam exam = examStorage.get(examId);
        return (exam != null) ? exam.getQuestions() : Collections.emptyList();
    }
}