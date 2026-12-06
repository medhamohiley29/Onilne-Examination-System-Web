package oes.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.ExamReport;
import oes.model.User;

/**
 * Reports for faculty (their exams and classes) and admins (everything).
 * GET /reports?exam=EX-101 opens one exam; GET /reports/export?exam=EX-101 downloads its CSV.
 */
@WebServlet({ "/reports", "/reports/export" })
public class ReportsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String examId = param(req, "exam");

        if (req.getServletPath().equals("/reports/export")) {
            export(req, resp, user, examId);
            return;
        }

        List<ExamReport> exams = Services.REPORTS.examReports(user);
        req.setAttribute("exams", exams);
        req.setAttribute("overall", Services.REPORTS.overall(exams));
        req.setAttribute("classReports", Services.REPORTS.classReports(user));
        req.setAttribute("bandLabels", ExamReport.BAND_LABELS);
        if (!examId.isEmpty()) {
            try {
                req.setAttribute("selected", Services.REPORTS.examReport(user, examId));
                req.setAttribute("attempts", Services.REPORTS.attempts(user, examId));
            } catch (ValidationException ex) {
                req.setAttribute("error", ex.getMessage());
            }
        }
        render(req, resp, "reports", "Reports", "reports");
    }

    private void export(HttpServletRequest req, HttpServletResponse resp, User user, String examId) throws IOException {
        try {
            String csv = Services.REPORTS.toCsv(user, examId);
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + examId.replaceAll("[^A-Za-z0-9-]", "")
                    + "-results.csv\"");
            // A byte-order mark makes Excel open the file as UTF-8, so names keep their accents.
            resp.getOutputStream().write(("﻿" + csv).getBytes(StandardCharsets.UTF_8));
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
            redirect(req, resp, "/reports");
        }
    }
}
