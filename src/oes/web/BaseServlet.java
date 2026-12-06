package oes.web;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import oes.model.Exam;
import oes.model.Role;
import oes.model.User;

/**
 * What every servlet needs: reading parameters, the logged-in user, showing a JSP and
 * one-time "flash" messages. Pages follow Post/Redirect/Get: a POST changes something, stores a
 * flash message and redirects, so refreshing the page never repeats the action.
 */
abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    static final String USER = "user";
    private static final String FLASH_SUCCESS = "flashSuccess";
    private static final String FLASH_ERROR = "flashError";

    /** Forwards to /WEB-INF/views/{view}.jsp; JSPs there can't be opened directly by URL. */
    protected void render(HttpServletRequest req, HttpServletResponse resp, String view,
                          String title, String activeNav) throws ServletException, IOException {
        req.setAttribute("pageTitle", title);
        req.setAttribute("activeNav", activeNav);
        moveFlashToRequest(req);
        addNotifications(req);
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(USER);
    }

    protected String dashboardPath(User user) {
        switch (user.getRole()) {
            case STUDENT: return "/student/dashboard";
            case FACULTY: return "/faculty/dashboard";
            default:      return "/admin/dashboard";
        }
    }

    /** A request parameter, trimmed; "" when it is missing. */
    protected String param(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value.trim();
    }

    /** A request parameter as a number; -1 when it is missing or not a number. */
    protected int intParam(HttpServletRequest req, String name) {
        try {
            return Integer.parseInt(param(req, name));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    protected String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    protected void flashSuccess(HttpServletRequest req, String message) {
        req.getSession().setAttribute(FLASH_SUCCESS, message);
    }

    protected void flashError(HttpServletRequest req, String message) {
        req.getSession().setAttribute(FLASH_ERROR, message);
    }

    private void moveFlashToRequest(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            for (String key : new String[] { FLASH_SUCCESS, FLASH_ERROR }) {
                Object message = session.getAttribute(key);
                if (message != null) {
                    req.setAttribute(key, message);
                    session.removeAttribute(key);
                }
            }
        }
    }

    /** The bell: a student's available exams, or a teacher's exams that still have no questions. */
    private void addNotifications(HttpServletRequest req) {
        User user = currentUser(req);
        if (user == null) {
            return;
        }
        if (user.getRole() == Role.STUDENT) {
            int available = availableExams().size();
            req.setAttribute("bellCount", available);
            req.setAttribute("bellText", available == 0 ? "No exams are waiting for you right now."
                    : "You have " + available + (available == 1 ? " exam" : " exams") + " available to attempt.");
            req.setAttribute("bellLink", "/student/exams");
        } else if (user.getRole() == Role.ADMIN) {
            int unplaced = Services.COURSES.studentsWithoutClass().size();
            req.setAttribute("bellCount", unplaced);
            req.setAttribute("bellText", unplaced == 0 ? "Every student is in a class."
                    : unplaced + (unplaced == 1 ? " student is" : " students are") + " not in a class yet.");
            req.setAttribute("bellLink", "/admin/students");
        } else {
            int empty = 0;
            for (Exam exam : Services.EXAMS.getManagedExams(user)) {
                if (exam.getQuestions() == null || exam.getQuestions().isEmpty()) {
                    empty++;
                }
            }
            req.setAttribute("bellCount", empty);
            req.setAttribute("bellText", empty == 0 ? "All your exams have questions."
                    : empty + (empty == 1 ? " exam has" : " exams have") + " no questions yet, so students cannot start them.");
            req.setAttribute("bellLink", "/faculty/questions");
        }
    }

    /** Exams a student can actually start: active, with at least one question. */
    protected List<Exam> availableExams() {
        List<Exam> available = new ArrayList<Exam>();
        for (Exam exam : Services.EXAMS.getAllExams()) {
            if ("ACTIVE".equalsIgnoreCase(exam.getStatus())
                    && exam.getQuestions() != null && !exam.getQuestions().isEmpty()) {
                available.add(exam);
            }
        }
        return available;
    }
}
