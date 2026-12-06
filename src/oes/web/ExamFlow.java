package oes.web;

import jakarta.servlet.http.HttpSession;

import oes.model.AttemptStatus;
import oes.model.Exam;
import oes.model.ExamAttempt;
import oes.model.User;

/** Starting and finishing an exam in a student's session. */
final class ExamFlow {

    static final String ACTIVE = "activeExam";
    private static final int NORMAL_TIMEOUT_SECONDS = 30 * 60;
    private static final int TIMEOUT_MARGIN_SECONDS = 5 * 60;

    private ExamFlow() { }

    static ActiveExam active(HttpSession session) {
        return session == null ? null : (ActiveExam) session.getAttribute(ACTIVE);
    }

    static ActiveExam start(HttpSession session, Exam exam) {
        ActiveExam active = new ActiveExam(exam);
        session.setAttribute(ACTIVE, active);
        // A student may think for a long time on one question: the login must outlast the exam.
        session.setMaxInactiveInterval(exam.getDurationMinutes() * 60 + TIMEOUT_MARGIN_SECONDS);
        return active;
    }

    /** Marks and saves the exam, returning the attempt; null if there was none or it was already saved. */
    static ExamAttempt finish(HttpSession session, AttemptStatus submission) {
        ActiveExam active = active(session);
        if (active == null) {
            return null;
        }
        session.removeAttribute(ACTIVE);
        session.setMaxInactiveInterval(NORMAL_TIMEOUT_SECONDS);
        return record(session, active, submission);
    }

    /** Called on every request: time may have run out while the student was on another page. */
    static void finishIfExpired(HttpSession session) {
        ActiveExam active = active(session);
        if (active != null && active.isExpired()) {
            ExamAttempt attempt = finish(session, AttemptStatus.AUTO_SUBMITTED);
            if (attempt != null) {
                session.setAttribute("flashError", "Time ran out, so \"" + attempt.getExamTitle()
                        + "\" was submitted automatically with your saved answers.");
            }
        }
    }

    /** Called when a session ends (logout or timeout) with an exam still open: the answers still count. */
    static void finishOnSessionEnd(HttpSession session) {
        ActiveExam active = active(session);
        if (active != null) {
            record(session, active, AttemptStatus.AUTO_SUBMITTED);
        }
    }

    private static ExamAttempt record(HttpSession session, ActiveExam active, AttemptStatus submission) {
        User user = (User) session.getAttribute(BaseServlet.USER);
        if (user == null || !active.markFinished()) {
            return null;
        }
        return Services.RESULTS.gradeAndRecord(user.getUserId(), active.getExamId(), active.getTitle(),
                active.getQuestions(), active.getAnswers(), submission);
    }
}
