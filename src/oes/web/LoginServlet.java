package oes.web;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import oes.exception.InvalidCredentialsException;
import oes.model.Role;
import oes.model.User;

/** Login page. "Remember me" keeps only the username and role in a cookie, never the password. */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String COOKIE_USER = "oesUser";
    private static final String COOKIE_ROLE = "oesRole";
    private static final int THIRTY_DAYS = 30 * 24 * 60 * 60;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        if (user != null) {
            redirect(req, resp, dashboardPath(user));
            return;
        }
        String remembered = cookie(req, COOKIE_USER);
        req.setAttribute("username", req.getParameter("registered") != null ? param(req, "registered") : remembered);
        req.setAttribute("role", req.getParameter("registered") != null ? "STUDENT" : cookie(req, COOKIE_ROLE));
        req.setAttribute("remember", !remembered.isEmpty());
        if (req.getParameter("expired") != null) {
            req.setAttribute("error", "Your session expired. Please log in again.");
        }
        render(req, resp, "login", "Login", null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = param(req, "username");
        String password = req.getParameter("password");
        String roleName = param(req, "role");
        boolean remember = req.getParameter("remember") != null;
        try {
            User user = Services.AUTH.login(username, password, parseRole(roleName));
            HttpSession session = req.getSession();
            req.changeSessionId();                  // stops session fixation attacks
            session.setAttribute(USER, user);
            if (remember) {
                addCookie(req, resp, COOKIE_USER, username, THIRTY_DAYS);
                addCookie(req, resp, COOKIE_ROLE, roleName, THIRTY_DAYS);
            } else {
                addCookie(req, resp, COOKIE_USER, "", 0);
                addCookie(req, resp, COOKIE_ROLE, "", 0);
            }
            redirect(req, resp, dashboardPath(user));
        } catch (InvalidCredentialsException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("role", roleName);
            req.setAttribute("remember", remember);
            render(req, resp, "login", "Login", null);
        }
    }

    private Role parseRole(String name) {
        try {
            return Role.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String cookie(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals(name)) {
                    return URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
                }
            }
        }
        return "";
    }

    private void addCookie(HttpServletRequest req, HttpServletResponse resp, String name, String value, int maxAge) {
        Cookie c = new Cookie(name, encode(value));
        c.setPath(req.getContextPath());
        c.setHttpOnly(true);
        c.setAttribute("SameSite", "Lax");
        c.setMaxAge(maxAge);
        resp.addCookie(c);
    }
}
