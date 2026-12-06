package oes.web;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import oes.model.Exam;
import oes.model.Question;

/**
 * One student's exam in progress, held in their HTTP session. The questions, the saved answers
 * and the deadline stay on the server: correct answers never reach the browser, and changing
 * the countdown in the browser can't buy more time.
 */
public final class ActiveExam {

    /** Answers arriving this soon after the deadline still count, to allow for network delay. */
    private static final long GRACE_MILLIS = 10_000;

    private final String examId;
    private final String title;
    private final List<Question> questions;
    private final String[] answers;
    private final long deadlineMillis;
    private final AtomicBoolean finished = new AtomicBoolean(false);

    ActiveExam(Exam exam) {
        this.examId = exam.getExamId();
        this.title = exam.getTitle();
        this.questions = new ArrayList<Question>(exam.getQuestions());
        this.answers = new String[questions.size()];
        this.deadlineMillis = System.currentTimeMillis() + exam.getDurationMinutes() * 60_000L;
    }

    /** True for the first caller only, so an exam is never recorded twice. */
    boolean markFinished() {
        return finished.compareAndSet(false, true);
    }

    boolean isExpired() {
        return System.currentTimeMillis() > deadlineMillis + GRACE_MILLIS;
    }

    synchronized void saveAnswer(int index, String answer) {
        if (index >= 0 && index < answers.length && !isExpired() && answer != null && answer.matches("[ABCD]")) {
            answers[index] = answer;
        }
    }


    public synchronized String[] getAnswers() {
        return answers.clone();
    }

    public synchronized int getAnsweredCount() {
        int count = 0;
        for (String answer : answers) {
            if (answer != null) {
                count++;
            }
        }
        return count;
    }

    public String getExamId() { return examId; }
    public String getTitle() { return title; }
    public List<Question> getQuestions() { return questions; }

    public long getRemainingSeconds() {
        return Math.max(0, (deadlineMillis - System.currentTimeMillis()) / 1000);
    }
}
