package oes.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import oes.dao.CourseDAO;
import oes.db.DBConnection;
import oes.exception.DataAccessException;
import oes.model.ClassStudent;
import oes.model.CourseAssignment;
import oes.model.SchoolClass;

/** MySQL-backed CourseDAO: classes, course_assignments and students.class_id. */
public class JdbcCourseDAO implements CourseDAO {

    /** Each class with its number of students (LEFT JOIN keeps classes that have none). */
    private static final String SELECT_CLASSES =
            "SELECT c.class_id, c.name, c.department, c.semester, COUNT(s.user_id) AS students "
          + "FROM classes c LEFT JOIN students s ON s.class_id = c.class_id ";
    private static final String GROUP_CLASSES = "GROUP BY c.class_id, c.name, c.department, c.semester ";

    private static final String SELECT_ASSIGNMENTS =
            "SELECT ca.assignment_id, ca.faculty_id, u.full_name, ca.class_id, c.name, c.department, c.semester, "
          + "       ca.subject, (SELECT COUNT(*) FROM students s WHERE s.class_id = ca.class_id) AS students "
          + "FROM course_assignments ca "
          + "JOIN users u ON u.user_id = ca.faculty_id "
          + "JOIN classes c ON c.class_id = ca.class_id ";

    private static final String SELECT_STUDENTS =
            "SELECT u.user_id, u.full_name, u.username, s.roll_no, u.email, s.class_id, c.name AS class_name "
          + "FROM students s JOIN users u ON u.user_id = s.user_id "
          + "LEFT JOIN classes c ON c.class_id = s.class_id ";

    @Override
    public List<SchoolClass> findAllClasses() {
        List<SchoolClass> list = new ArrayList<SchoolClass>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_CLASSES + GROUP_CLASSES + "ORDER BY c.name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClass(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the classes.", e);
        }
        return list;
    }

    @Override
    public Optional<SchoolClass> findClass(int classId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_CLASSES + "WHERE c.class_id = ? " + GROUP_CLASSES)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapClass(rs)) : Optional.<SchoolClass>empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the class.", e);
        }
    }

    @Override
    public int createClass(String name, String department, String semester) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO classes (name, department, semester) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, department);
            ps.setString(3, semester);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create class '" + name + "'.", e);
        }
    }

    @Override
    public void deleteClass(int classId) {
        update("DELETE FROM classes WHERE class_id = ?", classId, "Could not delete the class.");
    }

    @Override
    public List<CourseAssignment> findAssignments(Integer facultyId) {
        String sql = SELECT_ASSIGNMENTS + (facultyId != null ? "WHERE ca.faculty_id = ? " : "") + "ORDER BY c.name, ca.subject";
        List<CourseAssignment> list = new ArrayList<CourseAssignment>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (facultyId != null) {
                ps.setInt(1, facultyId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CourseAssignment(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getInt(4),
                            rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getInt(9)));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the courses.", e);
        }
        return list;
    }

    @Override
    public void assign(int facultyId, int classId, String subject) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO course_assignments (faculty_id, class_id, subject) VALUES (?, ?, ?)")) {
            ps.setInt(1, facultyId);
            ps.setInt(2, classId);
            ps.setString(3, subject);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not assign the course.", e);
        }
    }

    @Override
    public void unassign(int assignmentId) {
        update("DELETE FROM course_assignments WHERE assignment_id = ?", assignmentId, "Could not remove the course.");
    }

    @Override
    public List<ClassStudent> findStudents(Integer classId) {
        String sql = SELECT_STUDENTS + (classId != null ? "WHERE s.class_id = ? " : "") + "ORDER BY s.roll_no";
        List<ClassStudent> list = new ArrayList<ClassStudent>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (classId != null) {
                ps.setInt(1, classId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the students.", e);
        }
        return list;
    }

    @Override
    public Optional<ClassStudent> findStudent(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_STUDENTS + "WHERE s.user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapStudent(rs)) : Optional.<ClassStudent>empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the student.", e);
        }
    }

    @Override
    public void setStudentClass(int userId, Integer classId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE students SET class_id = ? WHERE user_id = ?")) {
            if (classId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, classId);
            }
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not change the student's class.", e);
        }
    }

    private void update(String sql, int id, String error) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(error, e);
        }
    }

    private static SchoolClass mapClass(ResultSet rs) throws SQLException {
        return new SchoolClass(rs.getInt("class_id"), rs.getString("name"), rs.getString("department"),
                rs.getString("semester"), rs.getInt("students"));
    }

    private static ClassStudent mapStudent(ResultSet rs) throws SQLException {
        return new ClassStudent(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("username"),
                rs.getString("roll_no"), rs.getString("email"), rs.getInt("class_id"), rs.getString("class_name"));
    }
}
