package oes.web;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import oes.model.Role;
import oes.model.User;

/**
 * The one place that decides who may open what: anonymous users go to the login page, and
 * /student, /faculty and /admin are limited by role. It also closes an exam whose time ran out.
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(BaseServlet.USER);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!isAllowed(user.getRole(), path)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        ExamFlow.finishIfExpired(session);
        chain.doFilter(request, response);
    }

    private boolean isPublic(String path) {
        return path.equals("/") || path.equals("") || path.equals("/login") || path.equals("/register")
                || path.startsWith("/assets/");
    }

    private boolean isAllowed(Role role, String path) {
        if (path.startsWith("/student/")) {
            return role == Role.STUDENT;
        }
        if (path.startsWith("/faculty/")) {
            return role == Role.FACULTY;
        }
        if (path.startsWith("/admin/")) {
            return role == Role.ADMIN;
        }
        if (path.startsWith("/reports")) {
            return role == Role.FACULTY || role == Role.ADMIN;
        }
        return true;   // shared pages for any logged-in user: /profile, /settings, /photo, /logout
    }
}
