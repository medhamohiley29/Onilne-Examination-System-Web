package oes.web;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.ExamReport;
import oes.model.Faculty;

/** Admin oversight of every exam: who created it, questions, attempts, and deleting it. */
@WebServlet("/admin/exams")
public class AdminExamsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, String> creators = new HashMap<String, String>();
        for (Faculty f : Services.AUTH.listFaculty()) {
            creators.put(String.valueOf(f.getUserId()), f.getFullName());
        }
        Map<String, Integer> attempts = new HashMap<String, Integer>();
        for (ExamReport r : Services.REPORTS.examReports(currentUser(req))) {
            attempts.put(r.getExamId(), r.getAttempts());
        }
        req.setAttribute("exams", Services.EXAMS.getAllExams());
        req.setAttribute("creators", creators);
        req.setAttribute("attemptCounts", attempts);
        render(req, resp, "admin/exams", "All Exams", "exams");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String examId = param(req, "examId");
        try {
            Services.EXAMS.deleteExam(currentUser(req), examId);
            flashSuccess(req, "Exam " + examId + " deleted. Students' past results for it are kept.");
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        redirect(req, resp, "/admin/exams");
    }
}
