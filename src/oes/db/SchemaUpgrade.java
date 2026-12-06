package oes.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Brings an existing oes_db up to date without losing data, so a database created
 * with an older db/schema.sql keeps working. Every step checks information_schema
 * first, so running it again does nothing.
 *
 * Phase-II additions: students.phone / department / semester and the exam_attempts table.
 * (A fresh install gets the same structure straight from db/schema.sql.)
 */
public final class SchemaUpgrade {

    private SchemaUpgrade() { }

    private static final String CREATE_ATTEMPTS =
            "CREATE TABLE exam_attempts ("
          + "  attempt_id    INT AUTO_INCREMENT PRIMARY KEY,"
          + "  student_id    INT          NOT NULL,"
          + "  exam_id       INT          NULL,"
          + "  exam_title    VARCHAR(150) NOT NULL,"
          + "  score         INT          NOT NULL,"
          + "  total_marks   INT          NOT NULL,"
          + "  percentage    DECIMAL(5,2) NOT NULL,"
          + "  result        ENUM('PASSED','FAILED') NOT NULL,"
          + "  submission    ENUM('SUBMITTED','AUTO_SUBMITTED') NOT NULL DEFAULT 'SUBMITTED',"
          + "  attempted_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,"
          + "  CONSTRAINT chk_attempt_score CHECK (score >= 0),"
          + "  CONSTRAINT fk_attempts_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,"
          + "  CONSTRAINT fk_attempts_exam FOREIGN KEY (exam_id) REFERENCES exams(exam_id) ON DELETE SET NULL,"
          + "  INDEX idx_attempts_student (student_id, attempted_at)"
          + ") ENGINE=InnoDB AUTO_INCREMENT=101";

    private static final String CREATE_PHOTOS =
            "CREATE TABLE user_photos ("
          + "  user_id  INT PRIMARY KEY,"
          + "  image    MEDIUMBLOB NOT NULL,"
          + "  CONSTRAINT fk_photos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE"
          + ") ENGINE=InnoDB";

    private static final String CREATE_CLASSES =
            "CREATE TABLE classes ("
          + "  class_id    INT AUTO_INCREMENT PRIMARY KEY,"
          + "  name        VARCHAR(40) NOT NULL,"
          + "  department  VARCHAR(80) NOT NULL,"
          + "  semester    VARCHAR(10) NOT NULL,"
          + "  CONSTRAINT uq_classes_name UNIQUE (name)"
          + ") ENGINE=InnoDB";

    private static final String CREATE_ASSIGNMENTS =
            "CREATE TABLE course_assignments ("
          + "  assignment_id  INT AUTO_INCREMENT PRIMARY KEY,"
          + "  faculty_id     INT NOT NULL,"
          + "  class_id       INT NOT NULL,"
          + "  subject        VARCHAR(80) NOT NULL,"
          + "  CONSTRAINT uq_course_class_subject UNIQUE (class_id, subject),"
          + "  CONSTRAINT fk_courses_faculty FOREIGN KEY (faculty_id) REFERENCES users(user_id) ON DELETE CASCADE,"
          + "  CONSTRAINT fk_courses_class FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE CASCADE"
          + ") ENGINE=InnoDB";

    /**
     * Classes, students' class, and which faculty teaches which subject to which class.
     * When the tables are first created, demo data is added for the demo accounts if they exist.
     */
    private static int applyCourses(Connection con) throws SQLException {
        int applied = 0;
        try (Statement st = con.createStatement()) {
            if (!tableExists(con, "classes")) {
                st.executeUpdate(CREATE_CLASSES);
                st.executeUpdate("INSERT INTO classes (name, department, semester) VALUES "
                        + "('CSE-A', 'Computer Science & Engineering', '5'), "
                        + "('CSE-B', 'Computer Science & Engineering', '5'), "
                        + "('IT-A', 'Information Technology', '3')");
                applied++;
            }
            if (addColumnIfMissing(con, "students", "class_id", "INT NULL") > 0) {
                st.executeUpdate("ALTER TABLE students ADD CONSTRAINT fk_students_class "
                        + "FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE SET NULL");
                // The demo student joins CSE-A.
                st.executeUpdate("UPDATE students s JOIN users u ON u.user_id = s.user_id "
                        + "SET s.class_id = (SELECT class_id FROM classes WHERE name = 'CSE-A') "
                        + "WHERE u.username = 'student'");
                applied++;
            }
            if (!tableExists(con, "course_assignments")) {
                st.executeUpdate(CREATE_ASSIGNMENTS);
                // The demo faculty teaches three courses, if that account still exists.
                st.executeUpdate("INSERT INTO course_assignments (faculty_id, class_id, subject) "
                        + "SELECT u.user_id, c.class_id, x.subject FROM users u "
                        + "JOIN (SELECT 'CSE-A' AS cls, 'Java Programming' AS subject "
                        + "      UNION ALL SELECT 'CSE-B', 'Java Programming' "
                        + "      UNION ALL SELECT 'CSE-A', 'Data Structures') x "
                        + "JOIN classes c ON c.name = x.cls "
                        + "WHERE u.username = 'faculty' AND u.role = 'FACULTY'");
                applied++;
            }
        }
        return applied;
    }

    /** Applies any missing changes. Returns how many were applied (0 when already up to date). */
    public static int apply(Connection con) throws SQLException {
        int applied = 0;
        applied += addColumnIfMissing(con, "students", "phone", "VARCHAR(20) NULL");
        applied += addColumnIfMissing(con, "students", "department", "VARCHAR(80) NULL");
        applied += addColumnIfMissing(con, "students", "semester", "VARCHAR(10) NULL");
        if (!tableExists(con, "exam_attempts")) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate(CREATE_ATTEMPTS);
            }
            applied++;
        }
        if (!tableExists(con, "user_photos")) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate(CREATE_PHOTOS);
            }
            applied++;
        }
        applied += applyCourses(con);
        return applied;
    }

    private static int addColumnIfMissing(Connection con, String table, String column, String definition)
            throws SQLException {
        String sql = "SELECT 1 FROM information_schema.COLUMNS "
                   + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, table);
            ps.setString(2, column);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return 0;
                }
            }
        }
        // Table and column names cannot be bound as ? parameters; these are fixed constants above.
        try (Statement st = con.createStatement()) {
            st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
        return 1;
    }

    private static boolean tableExists(Connection con, String table) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
