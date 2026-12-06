package oes.dao.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import oes.dao.AttemptDAO;
import oes.db.DBConnection;
import oes.exception.DataAccessException;
import oes.model.AttemptStatus;
import oes.model.ExamAttempt;

/** MySQL-backed AttemptDAO: one row in exam_attempts per submitted exam. */
public class JdbcAttemptDAO implements AttemptDAO {

    @Override
    public ExamAttempt save(ExamAttempt a) {
        // The sub-select stores NULL if the exam was deleted while the student was taking it,
        // so the result is still saved (with its title) instead of failing the foreign key.
        String sql = "INSERT INTO exam_attempts (student_id, exam_id, exam_title, score, total_marks, "
                   + "percentage, result, submission, attempted_at) "
                   + "VALUES (?, (SELECT e.exam_id FROM exams e WHERE e.exam_id = ?), ?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now().withNano(0);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getStudentId());
            int examDbId = JdbcExamDAO.parseExamId(a.getExamId());
            if (examDbId > 0) {
                ps.setInt(2, examDbId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, a.getExamTitle());
            ps.setInt(4, a.getScore());
            ps.setInt(5, a.getTotalMarks());
            ps.setBigDecimal(6, BigDecimal.valueOf(a.getPercentage()).setScale(2, RoundingMode.HALF_UP));
            ps.setString(7, a.isPassed() ? "PASSED" : "FAILED");
            ps.setString(8, a.getSubmission() == AttemptStatus.AUTO_SUBMITTED ? "AUTO_SUBMITTED" : "SUBMITTED");
            ps.setTimestamp(9, Timestamp.valueOf(now));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return a.withIdAndTime(keys.getInt(1), now);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the result of '" + a.getExamTitle() + "'.", e);
        }
    }

    @Override
    public List<ExamAttempt> findByStudent(int studentId) {
        String sql = "SELECT attempt_id, student_id, exam_id, exam_title, score, total_marks, percentage, "
                   + "result, submission, attempted_at FROM exam_attempts "
                   + "WHERE student_id = ? ORDER BY attempted_at, attempt_id";
        List<ExamAttempt> list = new ArrayList<ExamAttempt>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int examId = rs.getInt("exam_id");
                    boolean examGone = rs.wasNull();
                    list.add(new ExamAttempt(
                            rs.getInt("attempt_id"),
                            rs.getInt("student_id"),
                            examGone ? null : JdbcExamDAO.formatExamId(examId),
                            rs.getString("exam_title"),
                            rs.getInt("score"),
                            rs.getInt("total_marks"),
                            rs.getBigDecimal("percentage").doubleValue(),
                            rs.getString("result"),
                            AttemptStatus.valueOf(rs.getString("submission")),
                            rs.getTimestamp("attempted_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the exam results.", e);
        }
        return list;
    }
}
