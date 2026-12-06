package oes.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import oes.dao.impl.InMemoryAttemptDAO;
import oes.dao.impl.InMemoryCourseDAO;
import oes.dao.impl.InMemoryExamDAO;
import oes.dao.impl.InMemoryPhotoDAO;
import oes.dao.impl.InMemoryReportDAO;
import oes.dao.impl.InMemoryUserDAO;
import oes.dao.impl.JdbcAttemptDAO;
import oes.dao.impl.JdbcCourseDAO;
import oes.dao.impl.JdbcExamDAO;
import oes.dao.impl.JdbcPhotoDAO;
import oes.dao.impl.JdbcReportDAO;
import oes.dao.impl.JdbcUserDAO;
import oes.db.DBConnection;
import oes.db.SchemaUpgrade;

/**
 * Chooses the data-tier implementation once, at start-up.
 *
 * If MySQL is reachable and the schema exists, the JDBC DAOs are used.
 * Otherwise the app falls back to the in-memory DAOs so it still runs
 * (data is then lost on exit) and records WHY, so Main can tell the user.
 * Services and screens only ever see the UserDAO / ExamDAO / AttemptDAO interfaces.
 * Before the JDBC DAOs are used, SchemaUpgrade adds any tables or columns an older
 * database is missing (nothing is deleted).
 */
public final class DAOFactory {

    private static boolean initialised;
    private static boolean databaseMode;
    private static String fallbackReason = "";
    private static UserDAO userDAO;
    private static ExamDAO examDAO;
    private static AttemptDAO attemptDAO;
    private static PhotoDAO photoDAO;
    private static CourseDAO courseDAO;
    private static ReportDAO reportDAO;

    private DAOFactory() { }

    public static synchronized void init() {
        if (initialised) {
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {   // proves the schema is loaded
                rs.next();
            }
            try {
                int changes = SchemaUpgrade.apply(con);                            // adds Phase-II tables/columns
                if (changes > 0) {
                    System.out.println("Database upgraded: " + changes + " change(s) applied.");
                }
            } catch (SQLException e) {
                throw new SQLException("Database upgrade failed: " + e.getMessage(), e);
            }
            userDAO = new JdbcUserDAO();
            examDAO = new JdbcExamDAO();
            attemptDAO = new JdbcAttemptDAO();
            photoDAO = new JdbcPhotoDAO();
            courseDAO = new JdbcCourseDAO();
            reportDAO = new JdbcReportDAO();
            databaseMode = true;
        } catch (SQLException e) {
            userDAO = new InMemoryUserDAO();
            examDAO = InMemoryExamDAO.getInstance();
            InMemoryAttemptDAO attempts = new InMemoryAttemptDAO();
            attemptDAO = attempts;
            photoDAO = new InMemoryPhotoDAO();
            courseDAO = new InMemoryCourseDAO(userDAO);
            reportDAO = new InMemoryReportDAO(attempts, examDAO, courseDAO);
            databaseMode = false;
            fallbackReason = e.getMessage();
        }
        initialised = true;
    }

    public static synchronized UserDAO getUserDAO() {
        init();
        return userDAO;
    }

    public static synchronized ExamDAO getExamDAO() {
        init();
        return examDAO;
    }

    public static synchronized AttemptDAO getAttemptDAO() {
        init();
        return attemptDAO;
    }

    public static synchronized PhotoDAO getPhotoDAO() {
        init();
        return photoDAO;
    }

    public static synchronized CourseDAO getCourseDAO() {
        init();
        return courseDAO;
    }

    public static synchronized ReportDAO getReportDAO() {
        init();
        return reportDAO;
    }

    public static synchronized boolean isDatabaseMode() {
        init();
        return databaseMode;
    }

    public static synchronized String getFallbackReason() {
        init();
        return fallbackReason;
    }
}
