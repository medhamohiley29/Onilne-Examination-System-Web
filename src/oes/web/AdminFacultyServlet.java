package oes.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.DuplicateUserException;
import oes.exception.ValidationException;
import oes.model.Faculty;

/** Admin only: lists faculty accounts and creates new ones. */
@WebServlet("/admin/faculty")
public class AdminFacultyServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("facultyList", Services.AUTH.listFaculty());
        render(req, resp, "admin/faculty", "Faculty Accounts", "faculty");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Faculty f = Services.AUTH.registerFaculty(currentUser(req), param(req, "fullName"), param(req, "email"),
                    param(req, "department"), param(req, "username"), req.getParameter("password"));
            flashSuccess(req, "Faculty account '" + f.getUsername() + "' created.");
            redirect(req, resp, "/admin/faculty");
        } catch (ValidationException | DuplicateUserException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("facultyList", Services.AUTH.listFaculty());
            render(req, resp, "admin/faculty", "Faculty Accounts", "faculty");   // keeps what was typed
        }
    }
}
