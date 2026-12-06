package oes.web;

import java.io.IOException;

import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.Exam;
import oes.service.CourseService;
import oes.service.ExamService;

/** Exam Management: create exams, list them and delete them. */
@WebServlet("/faculty/exams")
public class FacultyExamsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final List<String> SUBJECTS = CourseService.SUBJECTS;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("exams", Services.EXAMS.getManagedExams(currentUser(req)));
        req.setAttribute("subjects", SUBJECTS);
        req.setAttribute("minDuration", ExamService.MIN_DURATION);
        req.setAttribute("maxDuration", ExamService.MAX_DURATION);
        req.setAttribute("minMarks", ExamService.MIN_TOTAL_MARKS);
        req.setAttribute("maxMarks", ExamService.MAX_TOTAL_MARKS);
        render(req, resp, "faculty/exams", "Exam Management", "exams");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String next = "/faculty/exams";
        try {
            if (param(req, "action").equals("delete")) {
                String examId = param(req, "examId");
                Services.EXAMS.deleteExam(currentUser(req), examId);
                flashSuccess(req, "Exam " + examId + " deleted. Students' past results for it are kept.");
            } else {
                if (!SUBJECTS.contains(param(req, "subject"))) {
                    throw new ValidationException("Choose a subject.");
                }
                Exam exam = Services.EXAMS.createExam(currentUser(req), param(req, "title"), param(req, "subject"),
                        intParam(req, "duration"), intParam(req, "totalMarks"));
                flashSuccess(req, "Exam " + exam.getExamId() + " created. Now add its questions.");
                next = "/faculty/questions?exam=" + encode(exam.getExamId());
            }
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        redirect(req, resp, next);
    }
}
