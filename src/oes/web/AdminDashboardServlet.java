package oes.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.ExamReport;
import oes.model.User;

/** Admin home: system-wide totals, class performance and quick links to the admin tools. */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User admin = currentUser(req);
        try {
            req.setAttribute("studentCount", Services.COURSES.listStudents(admin, "").size());
        } catch (ValidationException e) {
            req.setAttribute("studentCount", 0);
        }
        List<ExamReport> exams = Services.REPORTS.examReports(admin);
        req.setAttribute("facultyCount", Services.AUTH.listFaculty().size());
        req.setAttribute("classCount", Services.COURSES.listClasses().size());
        req.setAttribute("courseCount", Services.COURSES.listAssignments().size());
        req.setAttribute("examCount", exams.size());
        req.setAttribute("overall", Services.REPORTS.overall(exams));
        req.setAttribute("unplacedCount", Services.COURSES.studentsWithoutClass().size());
        req.setAttribute("classReports", Services.REPORTS.classReports(admin));
        render(req, resp, "admin/dashboard", "Dashboard", "dashboard");
    }
}
