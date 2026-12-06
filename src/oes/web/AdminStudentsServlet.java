package oes.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;

/** Admin: every student with their class; search, and move a student to another class. */
@WebServlet("/admin/students")
public class AdminStudentsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("students", Services.COURSES.listStudents(currentUser(req), param(req, "q")));
        } catch (ValidationException ex) {
            req.setAttribute("error", ex.getMessage());
        }
        req.setAttribute("classes", Services.COURSES.listClasses());
        render(req, resp, "admin/students", "Students", "students");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Services.COURSES.setStudentClass(currentUser(req), intParam(req, "studentId"), Math.max(0, intParam(req, "classId")));
            flashSuccess(req, "Class updated.");
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        String q = param(req, "q");
        redirect(req, resp, "/admin/students" + (q.isEmpty() ? "" : "?q=" + encode(q)));
    }
}
