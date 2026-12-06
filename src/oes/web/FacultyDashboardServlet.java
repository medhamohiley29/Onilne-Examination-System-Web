package oes.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.model.Exam;
import oes.model.User;

/** Faculty home: their courses and exams at a glance, the newest exams and quick links. */
@WebServlet("/faculty/dashboard")
public class FacultyDashboardServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final int RECENT_LIMIT = 3;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        List<Exam> exams = new ArrayList<Exam>(Services.EXAMS.getManagedExams(user));
        int active = 0, questions = 0;
        for (Exam exam : exams) {
            questions += exam.getQuestions() == null ? 0 : exam.getQuestions().size();
            if ("ACTIVE".equalsIgnoreCase(exam.getStatus())) {
                active++;
            }
        }
        Collections.reverse(exams);   // newest first
        req.setAttribute("activeCount", active);
        req.setAttribute("questionCount", questions);
        req.setAttribute("courseCount", Services.COURSES.coursesOf(user).size());
        req.setAttribute("recent", exams.subList(0, Math.min(RECENT_LIMIT, exams.size())));
        render(req, resp, "faculty/dashboard", "Dashboard", "dashboard");
    }
}
