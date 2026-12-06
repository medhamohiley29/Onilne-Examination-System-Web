package oes.service;

import java.util.List;
import java.util.Optional;

import oes.dao.DAOFactory;
import oes.dao.ExamDAO;
import oes.exception.ValidationException;
import oes.model.Exam;
import oes.model.Question;
import oes.model.Role;
import oes.model.User;

/**
 * Business-tier logic for exams and questions. Faculty may only change their own exams;
 * admins may change any. The check lives here so a hand-written request cannot bypass it.
 */
public class ExamService {

    public static final int MIN_DURATION = 15;
    public static final int MAX_DURATION = 180;
    public static final int MIN_TOTAL_MARKS = 10;
    public static final int MAX_TOTAL_MARKS = 500;
    public static final int MAX_QUESTION_MARKS = 100;

    private final ExamDAO examDAO;

    public ExamService() {
        this.examDAO = DAOFactory.getExamDAO();
    }

    public ExamService(ExamDAO examDAO) {
        this.examDAO = examDAO;
    }

    /** Validates and saves a new exam, and returns it with its assigned id. */
    public Exam createExam(User creator, String title, String subject, int duration, int totalMarks)
            throws ValidationException {
        if (creator.getRole() != Role.FACULTY) {
            throw new ValidationException("Only faculty create exams.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Exam title cannot be blank.");
        }
        if (title.trim().length() > 150) {
            throw new ValidationException("Exam title must be at most 150 characters.");
        }
        if (subject == null || subject.trim().isEmpty() || subject.trim().length() > 80) {
            throw new ValidationException("Choose a subject.");
        }
        if (duration < MIN_DURATION || duration > MAX_DURATION) {
            throw new ValidationException("Duration must be " + MIN_DURATION + " to " + MAX_DURATION + " minutes.");
        }
        if (totalMarks < MIN_TOTAL_MARKS || totalMarks > MAX_TOTAL_MARKS) {
            throw new ValidationException("Total marks must be " + MIN_TOTAL_MARKS + " to " + MAX_TOTAL_MARKS + ".");
        }
        // The id is assigned by the data tier (AUTO_INCREMENT in MySQL), not computed here.
        Exam exam = new Exam(null, title.trim(), subject.trim(), duration, totalMarks,
                String.valueOf(creator.getUserId()));
        examDAO.createExam(exam);
        return exam;
    }

    public void addQuestion(User actor, String examId, String questionText, String opA, String opB, String opC,
                            String opD, String correctOption, int marks) throws ValidationException {
        requireAuthor(actor, examId);
        if (questionText == null || questionText.trim().isEmpty()) {
            throw new ValidationException("Question text is required.");
        }
        if (questionText.trim().length() > 5000) {
            throw new ValidationException("Question text must be at most 5000 characters.");
        }
        String[] options = { opA, opB, opC, opD };
        for (String option : options) {
            if (option == null || option.trim().isEmpty()) {
                throw new ValidationException("All 4 multiple-choice options must be provided.");
            }
            if (option.trim().length() > 500) {
                throw new ValidationException("Each option must be at most 500 characters.");
            }
        }
        if (correctOption == null || !correctOption.trim().toUpperCase().matches("[ABCD]")) {
            throw new ValidationException("The correct option must be A, B, C or D.");
        }
        if (marks <= 0 || marks > MAX_QUESTION_MARKS) {
            throw new ValidationException("Marks must be 1 to " + MAX_QUESTION_MARKS + ".");
        }

        // Question id 0 = "not assigned yet"; the data tier fills in the real id.
        Question question = new Question(0, examId, questionText.trim(), opA.trim(), opB.trim(), opC.trim(),
                opD.trim(), correctOption.trim().toUpperCase(), marks);
        examDAO.addQuestionToExam(examId, question);
    }

    /** Saves the questions read from an Excel upload, all in one transaction. Returns how many. */
    public int importQuestions(User actor, String examId, List<Question> questions) throws ValidationException {
        requireAuthor(actor, examId);
        if (questions.isEmpty()) {
            throw new ValidationException("There are no questions to import.");
        }
        for (Question q : questions) {
            q.setExamId(examId);
        }
        examDAO.addQuestionsToExam(examId, questions);
        return questions.size();
    }

    /** Only the faculty member who created an exam writes its questions; admins oversee. */
    public Exam requireAuthor(User actor, String examId) throws ValidationException {
        Exam exam = requireCanManage(actor, examId);
        if (actor.getRole() != Role.FACULTY) {
            throw new ValidationException("Questions are added by the faculty member who created the exam.");
        }
        return exam;
    }

    public void deleteExam(User actor, String examId) throws ValidationException {
        requireCanManage(actor, examId);
        examDAO.deleteExam(examId);
    }

    /** Exams this person can manage: all for an admin, their own for faculty. */
    public List<Exam> getManagedExams(User user) {
        return user.getRole() == Role.ADMIN
                ? examDAO.getAllExams()
                : examDAO.getExamsByFaculty(String.valueOf(user.getUserId()));
    }

    public List<Exam> getAllExams() {
        return examDAO.getAllExams();
    }

    public Optional<Exam> getExam(String examId) {
        return examDAO.getExamById(examId);
    }

    /** Throws unless the exam exists and this person may change it. */
    public Exam requireCanManage(User actor, String examId) throws ValidationException {
        Optional<Exam> exam = examId == null ? Optional.<Exam>empty() : examDAO.getExamById(examId);
        if (!exam.isPresent()) {
            throw new ValidationException("A valid target exam must be selected.");
        }
        if (actor.getRole() != Role.ADMIN
                && !String.valueOf(actor.getUserId()).equals(exam.get().getCreatedByFacultyId())) {
            throw new ValidationException("You can only manage exams you created.");
        }
        return exam.get();
    }
}
