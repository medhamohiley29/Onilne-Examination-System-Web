package oes.web;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import oes.model.AttemptStatus;
import oes.model.Exam;
import oes.model.ExamAttempt;

/**
 * Taking an exam, one question per page.
 * GET  ?start=EX-101  shows the "are you ready?" page; GET ?q=N shows question N.
 * POST action=start   begins the exam and starts the server-side clock.
 * POST action=save    stores one answer in the background when a radio button is clicked.
 * POST action=nav     stores the answer and moves to another question, or submits (go=submit).
 * POST action=timeup  is sent by the page's countdown at zero.
 */
@WebServlet("/student/exam")
public class TakeExamServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        ActiveExam active = ExamFlow.active(session);

        if (active == null) {
            Optional<Exam> exam = Services.EXAMS.getExam(param(req, "start"));
            if (exam.isPresent() && isStartable(exam.get())) {
                req.setAttribute("exam", exam.get());
                render(req, resp, "student/startExam", "Begin Examination", "exams");
            } else {
                redirect(req, resp, "/student/exams");
            }
            return;
        }

        int last = active.getQuestions().size() - 1;
        int index = Math.max(0, Math.min(last, intParam(req, "q")));
        req.setAttribute("active", active);
        req.setAttribute("index", index);
        req.setAttribute("question", active.getQuestions().get(index));
        req.setAttribute("saved", active.getAnswers()[index]);
        req.setAttribute("last", last);
        render(req, resp, "student/takeExam", active.getTitle(), null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String action = param(req, "action");
        ActiveExam active = ExamFlow.active(session);

        if (action.equals("start")) {
            start(req, resp, session, active);
            return;
        }
        if (active == null) {
            // Already submitted (for example time ran out in another tab).
            if (action.equals("save")) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT);
            } else {
                redirect(req, resp, "/student/results");
            }
            return;
        }

        int index = intParam(req, "q");
        active.saveAnswer(index, param(req, "answer"));

        switch (action) {
            case "save":
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
                break;
            case "timeup":
                submit(req, resp, session, AttemptStatus.AUTO_SUBMITTED);
                break;
            default:
                String go = param(req, "go");
                if (go.equals("submit")) {
                    submit(req, resp, session, active.isExpired() ? AttemptStatus.AUTO_SUBMITTED : AttemptStatus.SUBMITTED);
                } else {
                    int target = go.equals("next") ? index + 1 : go.equals("prev") ? index - 1 : intParam(req, "go");
                    redirect(req, resp, "/student/exam?q=" + Math.max(0, target));
                }
                break;
        }
    }

    private void start(HttpServletRequest req, HttpServletResponse resp, HttpSession session, ActiveExam active)
            throws IOException {
        if (active != null) {
            redirect(req, resp, "/student/exam");   // only one exam at a time: return to the open one
            return;
        }
        Optional<Exam> exam = Services.EXAMS.getExam(param(req, "examId"));
        if (!exam.isPresent() || !isStartable(exam.get())) {
            flashError(req, "That exam is not available.");
            redirect(req, resp, "/student/exams");
            return;
        }
        ExamFlow.start(session, exam.get());
        redirect(req, resp, "/student/exam?q=0");
    }

    private void submit(HttpServletRequest req, HttpServletResponse resp, HttpSession session, AttemptStatus status)
            throws IOException {
        ExamAttempt attempt = ExamFlow.finish(session, status);
        if (attempt == null) {
            redirect(req, resp, "/student/results");
            return;
        }
        flashSuccess(req, status == AttemptStatus.AUTO_SUBMITTED
                ? "Time ran out, so your exam was submitted automatically with your saved answers."
                : "Your exam has been submitted.");
        redirect(req, resp, "/student/results?id=" + attempt.getAttemptId());
    }

    private boolean isStartable(Exam exam) {
        return "ACTIVE".equalsIgnoreCase(exam.getStatus())
                && exam.getQuestions() != null && !exam.getQuestions().isEmpty();
    }
}
