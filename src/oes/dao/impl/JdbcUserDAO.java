package oes.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import oes.dao.UserDAO;
import oes.db.DBConnection;
import oes.exception.DataAccessException;
import oes.model.Admin;
import oes.model.Faculty;
import oes.model.Role;
import oes.model.Student;
import oes.model.User;

/**
 * MySQL-backed UserDAO (Phase-II). Same contract as InMemoryUserDAO, so
 * AuthService and the screens do not change.
 *
 * Every query is a PreparedStatement: user input is bound as a parameter and
 * never concatenated into the SQL text, which prevents SQL injection.
 */
public class JdbcUserDAO implements UserDAO {

    /** One query builds any user: role-specific columns come from LEFT JOINs. */
    private static final String SELECT_USER =
            "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.role, "
          + "       s.roll_no, s.phone, s.department AS student_department, s.semester, f.department "
          + "FROM users u "
          + "LEFT JOIN students s ON s.user_id = u.user_id "
          + "LEFT JOIN faculty  f ON f.user_id = u.user_id ";

    @Override
    public void save(User user) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);              // users + role table must succeed together
            try {
                insertUser(con, user);
                if (user instanceof Student) {
                    insertStudent(con, (Student) user);
                } else if (user instanceof Faculty) {
                    insertFaculty(con, (Faculty) user);
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();                    // leave no half-saved account behind
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save user '" + user.getUsername() + "'.", e);
        }
    }

    private void insertUser(Connection con, User user) throws SQLException {
        String sql = "INSERT INTO users (user_id, username, password_hash, full_name, email, role) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, user.getUserId());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getRole().name());
            ps.executeUpdate();
        }
    }

    private void insertStudent(Connection con, Student s) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO students (user_id, roll_no, phone, department, semester) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, s.getUserId());
            ps.setString(2, s.getRollNo());
            ps.setString(3, emptyToNull(s.getPhone()));
            ps.setString(4, emptyToNull(s.getDepartment()));
            ps.setString(5, emptyToNull(s.getSemester()));
            ps.executeUpdate();
        }
    }

    /** Saves the editable profile: users (name, email) + students (roll no, phone, department, semester). */
    @Override
    public void updateStudentProfile(Student s) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);              // both tables or neither
            try (PreparedStatement u = con.prepareStatement(
                         "UPDATE users SET full_name = ?, email = ? WHERE user_id = ?");
                 PreparedStatement st = con.prepareStatement(
                         "UPDATE students SET roll_no = ?, phone = ?, department = ?, semester = ? WHERE user_id = ?")) {
                u.setString(1, s.getFullName());
                u.setString(2, s.getEmail());
                u.setInt(3, s.getUserId());
                st.setString(1, s.getRollNo());
                st.setString(2, emptyToNull(s.getPhone()));
                st.setString(3, emptyToNull(s.getDepartment()));
                st.setString(4, emptyToNull(s.getSemester()));
                st.setInt(5, s.getUserId());
                if (u.executeUpdate() == 0 || st.executeUpdate() == 0) {
                    throw new SQLException("Student " + s.getUserId() + " does not exist.");
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the profile.", e);
        }
    }

    @Override
    public void updateStaffProfile(int userId, String fullName, String email, String department) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);              // both tables or neither
            try (PreparedStatement u = con.prepareStatement(
                         "UPDATE users SET full_name = ?, email = ? WHERE user_id = ?");
                 PreparedStatement f = con.prepareStatement(
                         "UPDATE faculty SET department = ? WHERE user_id = ?")) {
                u.setString(1, fullName);
                u.setString(2, email);
                u.setInt(3, userId);
                if (u.executeUpdate() == 0) {
                    throw new SQLException("User " + userId + " does not exist.");
                }
                if (department != null) {
                    f.setString(1, department);
                    f.setInt(2, userId);
                    f.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the profile.", e);
        }
    }

    private static String emptyToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private void insertFaculty(Connection con, Faculty f) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO faculty (user_id, department) VALUES (?, ?)")) {
            ps.setInt(1, f.getUserId());
            ps.setString(2, f.getDepartment());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        // Case-insensitive because the column collation is utf8mb4_general_ci.
        String sql = SELECT_USER + "WHERE u.username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.<User>empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not look up user '" + username + "'.", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return exists("SELECT 1 FROM users WHERE username = ? LIMIT 1", username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists("SELECT 1 FROM users WHERE email = ? LIMIT 1", email);
    }

    @Override
    public boolean existsByRollNo(String rollNo) {
        return exists("SELECT 1 FROM students WHERE roll_no = ? LIMIT 1", rollNo);
    }

    private boolean exists(String sql, String value) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check for an existing record.", e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<User>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_USER + "ORDER BY u.user_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapUser(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the user list.", e);
        }
        return users;
    }

    /**
     * Stands in for AUTO_INCREMENT: AuthService asks for an id before it builds
     * the (immutable) User object. MAX+1 is safe for this single-user desktop app;
     * if two app instances raced, the PRIMARY KEY would reject the second insert.
     */
    @Override
    public int nextId() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COALESCE(MAX(user_id), 0) + 1 FROM users");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Could not generate a new user id.", e);
        }
    }

    @Override
    public void updatePassword(int userId, String passwordHash) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET password_hash = ? WHERE user_id = ?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            if (ps.executeUpdate() == 0) {
                throw new DataAccessException("User " + userId + " does not exist.");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not change the password.", e);
        }
    }

    /** Builds the right subclass (Student / Faculty / Admin) from the role column. */
    private User mapUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String hash = rs.getString("password_hash");
        String fullName = rs.getString("full_name");
        String email = rs.getString("email");
        Role role = Role.valueOf(rs.getString("role"));

        switch (role) {
            case STUDENT:
                return new Student(id, username, hash, fullName, email, nullToEmpty(rs.getString("roll_no")),
                        nullToEmpty(rs.getString("phone")), nullToEmpty(rs.getString("student_department")),
                        nullToEmpty(rs.getString("semester")));
            case FACULTY:
                return new Faculty(id, username, hash, fullName, email, nullToEmpty(rs.getString("department")));
            default:
                return new Admin(id, username, hash, fullName, email);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
