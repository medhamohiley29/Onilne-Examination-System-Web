package oes.web;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import oes.dao.DAOFactory;

/**
 * Application start and stop, and sessions ending. At start it connects to MySQL (or falls back
 * to demo mode). At stop it releases the driver so Tomcat can reload the app without a memory leak.
 */
@WebListener
public class AppListener implements ServletContextListener, HttpSessionListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        boolean database = DAOFactory.isDatabaseMode();
        event.getServletContext().setAttribute("demoMode", !database);
        if (!database) {
            // Details stay in the server log; visitors only see a general "demo mode" notice.
            event.getServletContext().log("OES is in DEMO mode, nothing will be saved. Reason: "
                    + DAOFactory.getFallbackReason());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        ClassLoader appLoader = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == appLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    event.getServletContext().log("Could not release the database driver", e);
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        try {
            ExamFlow.finishOnSessionEnd(event.getSession());
        } catch (RuntimeException e) {
            event.getSession().getServletContext().log("Could not save an exam when its session ended", e);
        }
    }
}
