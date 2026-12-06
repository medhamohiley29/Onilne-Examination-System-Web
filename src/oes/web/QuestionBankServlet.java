package oes.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.exception.ValidationException;
import oes.model.Exam;
import oes.model.Question;
import oes.model.User;
import oes.service.ExamService;

/** Question Bank: pick one of your exams (?exam=EX-101), see its questions and add more. */
@WebServlet("/faculty/questions")
public class QuestionBankServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        List<Exam> exams = Services.EXAMS.getManagedExams(user);
        Exam selected = null;
        String wanted = param(req, "exam");
        for (Exam exam : exams) {
            if (exam.getExamId().equals(wanted)) {
                selected = exam;
            }
        }
        if (selected == null && !exams.isEmpty()) {
            selected = exams.get(exams.size() - 1);
        }
        if (selected != null) {
            int marks = 0;
            for (Question q : selected.getQuestions()) {
                marks += q.getMarks();
            }
            req.setAttribute("questionMarks", marks);
        }
        req.setAttribute("exams", exams);
        req.setAttribute("selected", selected);
        req.setAttribute("maxMarks", ExamService.MAX_QUESTION_MARKS);
        render(req, resp, "faculty/questions", "Question Bank", "questions");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String examId = param(req, "examId");
        try {
            Services.EXAMS.addQuestion(currentUser(req), examId, param(req, "question"), param(req, "optionA"),
                    param(req, "optionB"), param(req, "optionC"), param(req, "optionD"),
                    param(req, "correct"), intParam(req, "marks"));
            flashSuccess(req, "Question added.");
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        redirect(req, resp, "/faculty/questions?exam=" + encode(examId));
    }
}
