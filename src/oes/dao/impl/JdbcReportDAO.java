package oes.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import oes.dao.ReportDAO;
import oes.db.DBConnection;
import oes.exception.DataAccessException;
import oes.model.ClassReport;
import oes.model.ExamReport;
import oes.model.ReportAttempt;

/**
 * MySQL-backed reports. The database does the counting: COUNT, AVG, MAX, MIN with GROUP BY,
 * and SUM(CASE ...) to count how many scores fall in each band in one pass.
 */
public class JdbcReportDAO implements ReportDAO {

    private static final String EXAM_REPORTS =
            "SELECT e.exam_id, e.title, e.subject, COUNT(*) AS attempts, COUNT(DISTINCT a.student_id) AS students, "
          + "       AVG(a.percentage) AS avg_pct, MAX(a.percentage) AS max_pct, MIN(a.percentage) AS min_pct, "
          + "       SUM(CASE WHEN a.result = 'PASSED' THEN 1 ELSE 0 END) AS passed, "
          + "       SUM(CASE WHEN a.percentage < 40 THEN 1 ELSE 0 END) AS band0, "
          + "       SUM(CASE WHEN a.percentage >= 40 AND a.percentage < 60 THEN 1 ELSE 0 END) AS band1, "
          + "       SUM(CASE WHEN a.percentage >= 60 AND a.percentage < 80 THEN 1 ELSE 0 END) AS band2, "
          + "       SUM(CASE WHEN a.percentage >= 80 THEN 1 ELSE 0 END) AS band3 "
          + "FROM exam_attempts a JOIN exams e ON e.exam_id = a.exam_id "
          + "GROUP BY e.exam_id, e.title, e.subject "
          + "ORDER BY e.exam_id";

    private static final String EXAM_ATTEMPTS =
            "SELECT a.attempt_id, u.full_name, s.roll_no, c.name AS class_name, a.score, a.total_marks, "
          + "       a.percentage, a.result, a.submission, a.attempted_at "
          + "FROM exam_attempts a "
          + "JOIN users u ON u.user_id = a.student_id "
          + "LEFT JOIN students s ON s.user_id = a.student_id "
          + "LEFT JOIN classes c ON c.class_id = s.class_id "
          + "WHERE a.exam_id = ? "
          + "ORDER BY a.percentage DESC, a.attempted_at";

    /** The attempts join is in the ON clause, so classes with no attempts still appear (LEFT JOIN). */
    private static final String CLASS_REPORTS =
            "SELECT c.class_id, c.name, c.department, c.semester, "
          + "       COUNT(DISTINCT s.user_id) AS students, COUNT(a.attempt_id) AS attempts, "
          + "       AVG(a.percentage) AS avg_pct, SUM(CASE WHEN a.result = 'PASSED' THEN 1 ELSE 0 END) AS passed "
          + "FROM classes c "
          + "LEFT JOIN students s ON s.class_id = c.class_id "
          + "LEFT JOIN exam_attempts a ON a.student_id = s.user_id %s "
          + "%s "
          + "GROUP BY c.class_id, c.name, c.department, c.semester "
          + "ORDER BY c.name";

    @Override
    public List<ExamReport> examReports() {
        List<ExamReport> list = new ArrayList<ExamReport>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(EXAM_REPORTS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int[] bands = { rs.getInt("band0"), rs.getInt("band1"), rs.getInt("band2"), rs.getInt("band3") };
                list.add(new ExamReport(JdbcExamDAO.formatExamId(rs.getInt("exam_id")), rs.getString("title"),
                        rs.getString("subject"), rs.getInt("attempts"), rs.getInt("students"), rs.getDouble("avg_pct"),
                        rs.getDouble("max_pct"), rs.getDouble("min_pct"), rs.getInt("passed"), bands));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not build the exam report.", e);
        }
        return list;
    }

    @Override
    public List<ReportAttempt> attemptsForExam(String examId) {
        List<ReportAttempt> list = new ArrayList<ReportAttempt>();
        int id = JdbcExamDAO.parseExamId(examId);
        if (id < 0) {
            return list;
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(EXAM_ATTEMPTS)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp at = rs.getTimestamp("attempted_at");
                    list.add(new ReportAttempt(rs.getInt("attempt_id"), rs.getString("full_name"), rs.getString("roll_no"),
                            rs.getString("class_name"), rs.getInt("score"), rs.getInt("total_marks"),
                            rs.getBigDecimal("percentage").doubleValue(), rs.getString("result"),
                            "AUTO_SUBMITTED".equals(rs.getString("submission")), at == null ? null : at.toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the attempts for " + examId + ".", e);
        }
        return list;
    }

    @Override
    public List<ClassReport> classReports(Integer facultyId) {
        String attemptFilter = facultyId != null
                ? "AND a.exam_id IN (SELECT exam_id FROM exams WHERE created_by = ?)" : "";
        String classFilter = facultyId != null
                ? "WHERE c.class_id IN (SELECT class_id FROM course_assignments WHERE faculty_id = ?)" : "";
        List<ClassReport> list = new ArrayList<ClassReport>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(String.format(CLASS_REPORTS, attemptFilter, classFilter))) {
            if (facultyId != null) {
                ps.setInt(1, facultyId);
                ps.setInt(2, facultyId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ClassReport(rs.getInt("class_id"), rs.getString("name"), rs.getString("department"),
                            rs.getString("semester"), rs.getInt("students"), rs.getInt("attempts"),
                            rs.getDouble("avg_pct"), rs.getInt("passed")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not build the class report.", e);
        }
        return list;
    }
}
