package oes.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.SchoolClass;
import oes.model.User;
import oes.service.CourseService;

/** Admin: create and delete classes, and assign faculty to teach a subject to a class. */
@WebServlet("/admin/classes")
public class AdminClassesServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("classes", Services.COURSES.listClasses());
        req.setAttribute("assignments", Services.COURSES.listAssignments());
        req.setAttribute("facultyList", Services.AUTH.listFaculty());
        req.setAttribute("subjects", CourseService.SUBJECTS);
        render(req, resp, "admin/classes", "Classes & Courses", "classes");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = currentUser(req);
        try {
            switch (param(req, "action")) {
                case "createClass":
                    SchoolClass c = Services.COURSES.createClass(admin, param(req, "name"), param(req, "department"),
                            param(req, "semester"));
                    flashSuccess(req, "Class " + c.getName() + " created.");
                    break;
                case "deleteClass":
                    Services.COURSES.deleteClass(admin, intParam(req, "classId"));
                    flashSuccess(req, "Class deleted. Its students are now without a class.");
                    break;
                case "assign":
                    Services.COURSES.assign(admin, intParam(req, "facultyId"), intParam(req, "classId"), param(req, "subject"));
                    flashSuccess(req, "Course assigned.");
                    break;
                case "unassign":
                    Services.COURSES.unassign(admin, intParam(req, "assignmentId"));
                    flashSuccess(req, "Course removed.");
                    break;
                default:
                    break;
            }
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        redirect(req, resp, "/admin/classes");
    }
}
