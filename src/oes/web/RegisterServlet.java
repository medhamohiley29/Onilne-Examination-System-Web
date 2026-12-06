package oes.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.DuplicateUserException;
import oes.exception.ValidationException;
import oes.model.Student;

/** Registration page for new students, who also pick their class. */
@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("classes", Services.COURSES.listClasses());
        render(req, resp, "register", "Register", null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int classId = intParam(req, "classId");
            boolean classesExist = !Services.COURSES.listClasses().isEmpty();
            if (classesExist) {
                Services.COURSES.requireClass(classId);   // checked before the account is created
            }
            Student s = Services.AUTH.registerStudent(param(req, "fullName"), param(req, "rollNo"), param(req, "email"),
                    param(req, "username"), req.getParameter("password"), req.getParameter("confirm"));
            if (classesExist) {
                Services.COURSES.joinClassAtRegistration(s.getUserId(), classId);
            }
            flashSuccess(req, "Registration successful. You can now log in as " + s.getUsername() + ".");
            redirect(req, resp, "/login?registered=" + encode(s.getUsername()));
        } catch (ValidationException | DuplicateUserException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("classes", Services.COURSES.listClasses());
            render(req, resp, "register", "Register", null);   // the JSP refills the fields, except passwords
        }
    }
}
