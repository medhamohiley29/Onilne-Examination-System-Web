package oes.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.model.Exam;
import oes.model.ExamAttempt;

/** Student home: counters, the next exams and quick links. */
@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final int UPCOMING_LIMIT = 2;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Exam> available = availableExams();
        List<ExamAttempt> attempts = Services.RESULTS.getAttempts(currentUser(req).getUserId());
        double total = 0;
        for (ExamAttempt a : attempts) {
            total += a.getPercentage();
        }
        req.setAttribute("availableCount", available.size());
        req.setAttribute("upcoming", available.subList(0, Math.min(UPCOMING_LIMIT, available.size())));
        req.setAttribute("completedCount", attempts.size());
        req.setAttribute("average", attempts.isEmpty() ? null : Math.round(total / attempts.size()) + "%");
        render(req, resp, "student/dashboard", "Dashboard", "dashboard");
    }
}
