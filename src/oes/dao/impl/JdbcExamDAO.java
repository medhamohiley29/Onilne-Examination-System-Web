package oes.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import oes.dao.ExamDAO;
import oes.db.DBConnection;
import oes.exception.DataAccessException;
import oes.model.Exam;
import oes.model.Question;

/**
 * MySQL-backed ExamDAO (Phase-II). Same contract as InMemoryExamDAO.
 *
 * Mapping notes:
 *  - The model keeps String exam ids ("EX-101"); the table uses an INT
 *    AUTO_INCREMENT key. Conversion happens only here (formatExamId / parseExamId),
 *    so no screen or service has to change.
 *  - A Question's four options (optionA..D + correctOption) are stored as four
 *    rows in question_options. They are rebuilt into the same Question object
 *    on the way out.
 */
public class JdbcExamDAO implements ExamDAO {

    private static final List<String> VALID_STATUS = Arrays.asList("DRAFT", "ACTIVE", "CLOSED");
    private static final String[] LABELS = { "A", "B", "C", "D" };

    private static final String SELECT_EXAM =
            "SELECT exam_id, title, subject, duration_minutes, total_marks, status, created_by FROM exams ";

    // ------------------------------------------------------------------ create

    @Override
    public void createExam(Exam exam) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int newId = insertExam(con, exam);
                exam.setExamId(formatExamId(newId));          // DB decides the id, model learns it

                List<Question> attached = exam.getQuestions() == null
                        ? new ArrayList<Question>() : new ArrayList<Question>(exam.getQuestions());
                for (Question q : attached) {                  // exams built with questions are saved whole
                    insertQuestion(con, newId, q);
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save exam '" + exam.getTitle() + "'.", e);
        }
    }

    private int insertExam(Connection con, Exam exam) throws SQLException {
        String sql = "INSERT INTO exams (title, subject, duration_minutes, total_marks, status, created_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exam.getTitle());
            ps.setString(2, exam.getSubject());
            ps.setInt(3, exam.getDurationMinutes());
            ps.setInt(4, exam.getTotalMarks());
            ps.setString(5, exam.getStatus() == null ? "ACTIVE" : exam.getStatus().toUpperCase());
            ps.setInt(6, parseUserId(exam.getCreatedByFacultyId()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // --------------------------------------------------------------- questions

    @Override
    public void addQuestionToExam(String examId, Question question) {
        int id = parseExamId(examId);
        if (id < 0) {
            throw new DataAccessException("'" + examId + "' is not a valid exam id.");
        }
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);          // question row + its 4 option rows: all or nothing
            try {
                insertQuestion(con, id, question);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
            question.setExamId(formatExamId(id));
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {   // integrity violation
                throw new DataAccessException("Exam " + examId + " does not exist.", e);
            }
            throw new DataAccessException("Could not add the question to exam " + examId + ".", e);
        }
    }

    @Override
    public void addQuestionsToExam(String examId, List<Question> questions) {
        int id = parseExamId(examId);
        if (id < 0) {
            throw new DataAccessException("'" + examId + "' is not a valid exam id.");
        }
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);          // the whole upload is one transaction
            try {
                for (Question q : questions) {
                    insertQuestion(con, id, q);
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the uploaded questions to exam " + examId + ".", e);
        }
    }

    /** Inserts one question and its four options inside the caller's transaction. */
    private void insertQuestion(Connection con, int examDbId, Question q) throws SQLException {
        String correct = q.getCorrectOption() == null ? "" : q.getCorrectOption().trim().toUpperCase();
        if (!correct.matches("[ABCD]")) {
            throw new DataAccessException("The correct option must be A, B, C or D.");
        }

        int questionId;
        String qSql = "INSERT INTO questions (exam_id, question_text, marks) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(qSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, examDbId);
            ps.setString(2, q.getQuestionText());
            ps.setInt(3, q.getMarks());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                questionId = keys.getInt(1);
            }
        }

        String[] texts = { q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD() };
        String oSql = "INSERT INTO question_options (question_id, option_label, option_text, is_correct) "
                    + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(oSql)) {
            for (int i = 0; i < LABELS.length; i++) {
                ps.setInt(1, questionId);
                ps.setString(2, LABELS[i]);
                ps.setString(3, texts[i]);
                ps.setBoolean(4, LABELS[i].equals(correct));
                ps.addBatch();                                   // one round trip for all 4 options
            }
            ps.executeBatch();
        }
        q.setQuestionId(questionId);
        q.setExamId(formatExamId(examDbId));
    }

    @Override
    public List<Question> getQuestionsForExam(String examId) {
        int id = parseExamId(examId);
        if (id < 0) {
            return new ArrayList<Question>();
        }
        try (Connection con = DBConnection.getConnection()) {
            Map<Integer, Exam> holder = new LinkedHashMap<Integer, Exam>();
            Exam shell = new Exam();                              // only used to collect the questions
            holder.put(id, shell);
            loadQuestions(con, holder, id);
            return new ArrayList<Question>(shell.getQuestions());
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the questions for exam " + examId + ".", e);
        }
    }

    // ------------------------------------------------------------------- reads

    @Override
    public Optional<Exam> getExamById(String examId) {
        int id = parseExamId(examId);
        if (id < 0) {
            return Optional.empty();
        }
        try (Connection con = DBConnection.getConnection()) {
            Map<Integer, Exam> exams = new LinkedHashMap<Integer, Exam>();
            try (PreparedStatement ps = con.prepareStatement(SELECT_EXAM + "WHERE exam_id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        exams.put(rs.getInt("exam_id"), mapExam(rs));
                    }
                }
            }
            if (exams.isEmpty()) {
                return Optional.empty();
            }
            loadQuestions(con, exams, id);
            return Optional.of(exams.get(id));
        } catch (SQLException e) {
            throw new DataAccessException("Could not load exam " + examId + ".", e);
        }
    }

    @Override
    public List<Exam> getAllExams() {
        return queryExams("ORDER BY exam_id", null);
    }

    @Override
    public List<Exam> getExamsByFaculty(String facultyId) {
        int creator;
        try {
            creator = Integer.parseInt(facultyId.trim());
        } catch (RuntimeException e) {                            // null or non-numeric: nothing matches
            return new ArrayList<Exam>();
        }
        return queryExams("WHERE created_by = ? ORDER BY exam_id", creator);
    }

    /** Loads exams, then attaches all their questions with ONE extra query (not one per exam). */
    private List<Exam> queryExams(String tail, Integer param) {
        try (Connection con = DBConnection.getConnection()) {
            Map<Integer, Exam> exams = new LinkedHashMap<Integer, Exam>();
            try (PreparedStatement ps = con.prepareStatement(SELECT_EXAM + tail)) {
                if (param != null) {
                    ps.setInt(1, param);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        exams.put(rs.getInt("exam_id"), mapExam(rs));
                    }
                }
            }
            if (!exams.isEmpty()) {
                loadQuestions(con, exams, null);
            }
            return new ArrayList<Exam>(exams.values());
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the exam list.", e);
        }
    }

    /**
     * Joins questions with their options and rebuilds the 4-option Question objects.
     * Rows are ordered so that one question's options arrive together (A, B, C, D).
     * Questions whose exam is not in the map are skipped.
     */
    private void loadQuestions(Connection con, Map<Integer, Exam> exams, Integer onlyExamId) throws SQLException {
        String sql = "SELECT q.question_id, q.exam_id, q.question_text, q.marks, "
                   + "       o.option_label, o.option_text, o.is_correct "
                   + "FROM questions q JOIN question_options o ON o.question_id = q.question_id "
                   + (onlyExamId != null ? "WHERE q.exam_id = ? " : "")
                   + "ORDER BY q.exam_id, q.question_id, o.option_label";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (onlyExamId != null) {
                ps.setInt(1, onlyExamId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                int currentQuestionId = -1;
                Question current = null;
                while (rs.next()) {
                    int questionId = rs.getInt("question_id");
                    if (questionId != currentQuestionId) {            // first row of a new question
                        currentQuestionId = questionId;
                        int examDbId = rs.getInt("exam_id");
                        Exam owner = exams.get(examDbId);
                        if (owner == null) {
                            current = null;
                        } else {
                            current = new Question();
                            current.setQuestionId(questionId);
                            current.setExamId(formatExamId(examDbId));
                            current.setQuestionText(rs.getString("question_text"));
                            current.setMarks(rs.getInt("marks"));
                            owner.addQuestion(current);
                        }
                    }
                    if (current != null) {
                        applyOption(current, rs.getString("option_label"),
                                rs.getString("option_text"), rs.getBoolean("is_correct"));
                    }
                }
            }
        }
    }

    private void applyOption(Question q, String label, String text, boolean correct) {
        switch (label) {
            case "A": q.setOptionA(text); break;
            case "B": q.setOptionB(text); break;
            case "C": q.setOptionC(text); break;
            case "D": q.setOptionD(text); break;
            default: return;
        }
        if (correct) {
            q.setCorrectOption(label);
        }
    }

    private Exam mapExam(ResultSet rs) throws SQLException {
        Exam exam = new Exam(
                formatExamId(rs.getInt("exam_id")),
                rs.getString("title"),
                rs.getString("subject"),
                rs.getInt("duration_minutes"),
                rs.getInt("total_marks"),
                String.valueOf(rs.getInt("created_by")));
        exam.setStatus(rs.getString("status"));
        return exam;
    }

    // ----------------------------------------------------------- update/delete

    @Override
    public void updateExamStatus(String examId, String status) {
        int id = parseExamId(examId);
        if (id < 0) {
            return;
        }
        String normalised = status == null ? "" : status.trim().toUpperCase();
        if (!VALID_STATUS.contains(normalised)) {
            throw new DataAccessException("Status must be one of " + VALID_STATUS + ".");
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE exams SET status = ? WHERE exam_id = ?")) {
            ps.setString(1, normalised);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the status of exam " + examId + ".", e);
        }
    }

    @Override
    public void deleteExam(String examId) {
        int id = parseExamId(examId);
        if (id < 0) {
            return;
        }
        // ON DELETE CASCADE removes the exam's questions and their options too.
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM exams WHERE exam_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete exam " + examId + ".", e);
        }
    }

    // ----------------------------------------------------------------- helpers

    static String formatExamId(int dbId) {
        return "EX-" + dbId;
    }

    /** "EX-101" (or just "101") -> 101. Returns -1 when the text is not an exam id. */
    static int parseExamId(String examId) {
        if (examId == null) {
            return -1;
        }
        String s = examId.trim().toUpperCase();
        if (s.startsWith("EX-")) {
            s = s.substring(3);
        }
        try {
            int id = Integer.parseInt(s);
            return id > 0 ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int parseUserId(String facultyId) {
        try {
            return Integer.parseInt(facultyId.trim());
        } catch (RuntimeException e) {
            throw new DataAccessException("'" + facultyId + "' is not a valid creator id (expected a user id).");
        }
    }
}
