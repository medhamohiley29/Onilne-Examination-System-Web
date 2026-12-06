package oes.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single place that knows how to reach the database.
 *
 * Settings come from db.properties on the classpath (src/db.properties, copied to
 * WEB-INF/classes). A web app cannot use a relative file path because Tomcat's working
 * directory is not the project folder. -Does.db.url / oes.db.user / oes.db.password
 * system properties override the file.
 *
 * Every DAO call opens its own short-lived Connection inside try-with-resources and closes
 * it again. A connection pool (Tomcat's DataSource or HikariCP) is the upgrade for heavy traffic.
 */
public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final int LOGIN_TIMEOUT_SECONDS = 5;

    private static Properties config;

    private DBConnection() { }

    /** Opens a new connection. The caller must close it (use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = settings();
        loadDriver();
        DriverManager.setLoginTimeout(LOGIN_TIMEOUT_SECONDS);
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }

    /**
     * Unlike a desktop app, this explicit load is required: Tomcat initialises DriverManager
     * before web apps start, so a driver in WEB-INF/lib does not register itself automatically.
     */
    private static void loadDriver() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found in WEB-INF/lib.", e);
        }
    }

    private static synchronized Properties settings() {
        if (config == null) {
            Properties p = new Properties();
            p.setProperty("db.url",
                    "jdbc:mysql://localhost:3306/oes_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
            p.setProperty("db.user", "root");
            p.setProperty("db.password", "");

            try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (in != null) {
                    p.load(in);
                }
            } catch (IOException e) {
                System.err.println("Could not read " + CONFIG_FILE + ", using defaults: " + e.getMessage());
            }
            override(p, "db.url", "oes.db.url");
            override(p, "db.user", "oes.db.user");
            override(p, "db.password", "oes.db.password");
            config = p;
        }
        return config;
    }

    /**
     * A -Does.db.* system property wins; otherwise an OES_DB_URL / OES_DB_USER / OES_DB_PASSWORD
     * environment variable (how Cloud Run passes settings, so no password is stored in the code).
     */
    private static void override(Properties p, String key, String systemProperty) {
        String value = System.getProperty(systemProperty);
        if (value == null) {
            value = System.getenv(systemProperty.toUpperCase().replace('.', '_'));
        }
        if (value != null) {
            p.setProperty(key, value);
        }
    }
}
