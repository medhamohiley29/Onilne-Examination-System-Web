package oes.web;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.CourseAssignment;
import oes.model.User;

/** Course Management: the subjects a faculty member teaches, in which classes, and how many students each has. */
@WebServlet("/faculty/courses")
public class CoursesServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        List<CourseAssignment> courses = Services.COURSES.coursesOf(user);
        Set<Integer> classes = new HashSet<Integer>();
        int students = 0;
        for (CourseAssignment c : courses) {
            if (classes.add(c.getClassId())) {
                students += c.getStudentCount();   // count each class once
            }
        }
        req.setAttribute("courses", courses);
        req.setAttribute("classCount", classes.size());
        req.setAttribute("studentCount", students);

        int classId = intParam(req, "class");
        if (classId > 0) {
            try {
                req.setAttribute("roster", Services.COURSES.studentsOfClass(user, classId));
                req.setAttribute("rosterClass", Services.COURSES.requireClass(classId));
            } catch (ValidationException ex) {
                req.setAttribute("error", ex.getMessage());
            }
        }
        render(req, resp, "faculty/courses", "Course Management", "courses");
    }
}
