package oes.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.model.ExamAttempt;

/** My Results: counters, an exam filter (?exam=title), the table, and one attempt's details (?id=101). */
@WebServlet("/student/results")
public class StudentResultsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int studentId = currentUser(req).getUserId();
        List<ExamAttempt> all = Services.RESULTS.getAttempts(studentId);
        String chosen = param(req, "exam");

        Set<String> titles = new LinkedHashSet<String>();
        List<ExamAttempt> shown = new ArrayList<ExamAttempt>();
        int passed = 0;
        for (ExamAttempt a : all) {
            titles.add(a.getExamTitle());
            if (chosen.isEmpty() || chosen.equals(a.getExamTitle())) {
                shown.add(a);
                if (a.isPassed()) {
                    passed++;
                }
            }
        }
        req.setAttribute("titles", titles);
        req.setAttribute("chosen", chosen);
        req.setAttribute("attempts", shown);
        req.setAttribute("totalCount", shown.size());
        req.setAttribute("passedCount", passed);
        req.setAttribute("failedCount", shown.size() - passed);

        int id = intParam(req, "id");
        if (id > 0) {
            req.setAttribute("detail", Services.RESULTS.getAttempt(studentId, id));   // own attempts only
        }
        render(req, resp, "student/results", "My Results", "results");
    }
}
