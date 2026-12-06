package oes.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.model.Role;
import oes.model.User;

/** My Profile, for every role. Details are edited on the Settings page. */
@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        if (user.getRole() == Role.STUDENT) {
            Services.COURSES.studentInfo(user.getUserId()).ifPresent(s -> req.setAttribute("className", s.getClassName()));
        } else if (user.getRole() == Role.FACULTY) {
            req.setAttribute("courseCount", Services.COURSES.coursesOf(user).size());
        }
        render(req, resp, "profile", "My Profile", "profile");
    }
}
