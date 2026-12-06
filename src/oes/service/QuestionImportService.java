package oes.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import oes.model.Question;
import oes.util.SheetReader;

/**
 * Turns an uploaded Excel sheet into questions.
 *
 * Layout (one question per row):
 *   A: question  B-E: options A to D  F: correct answer  G: marks (optional, default 1)
 * The correct answer may be the letter (A-D), the option number (1-4) or the option's exact text.
 * A first row that isn't a valid question (a heading row) is skipped. Every row is checked;
 * if any row has a problem, nothing is imported and the problem rows are listed.
 */
public class QuestionImportService {

    public static final int MAX_QUESTIONS = 500;
    public static final long MAX_FILE_BYTES = 5L * 1024 * 1024;
    private static final int MAX_LISTED_ERRORS = 25;
    private static final Pattern LETTER = Pattern.compile("^(?:OPTION\\s*)?\\(?([ABCD])\\)?[.)]?$");

    /** What a file contained: the questions it would add, or why it can't be imported. */
    public static final class Result {
        private final List<Question> questions;
        private final List<String> errors;
        private final boolean headerSkipped;

        Result(List<Question> questions, List<String> errors, boolean headerSkipped) {
            this.questions = questions;
            this.errors = errors;
            this.headerSkipped = headerSkipped;
        }

        public List<Question> getQuestions() { return questions; }
        public List<String> getErrors() { return errors; }
        public boolean isHeaderSkipped() { return headerSkipped; }
        public boolean isOk() { return errors.isEmpty() && !questions.isEmpty(); }
    }

    public Result parse(byte[] data, String fileName) {
        List<Question> questions = new ArrayList<Question>();
        List<String> errors = new ArrayList<String>();
        List<SheetReader.Row> rows;
        try {
            rows = SheetReader.read(data, fileName);
        } catch (IOException e) {
            errors.add(e.getMessage());
            return new Result(questions, errors, false);
        }

        boolean first = true;
        boolean headerSkipped = false;
        int problems = 0;
        for (SheetReader.Row row : rows) {
            if (row.isBlank()) {
                continue;
            }
            if (first) {
                first = false;
                if (isHeading(row)) {   // "Question | Option A | ... | Correct Answer | Marks"
                    headerSkipped = true;
                    continue;
                }
            }
            String problem = check(row);
            if (problem != null) {
                if (++problems <= MAX_LISTED_ERRORS) {
                    errors.add("Row " + row.getNumber() + ": " + problem);
                }
                continue;
            }
            questions.add(toQuestion(row));
        }
        if (problems > MAX_LISTED_ERRORS) {
            errors.add("...and " + (problems - MAX_LISTED_ERRORS) + " more rows with problems.");
        }
        if (questions.size() > MAX_QUESTIONS) {
            errors.add(0, "A file can add at most " + MAX_QUESTIONS + " questions; this one has " + questions.size() + ".");
        }
        if (errors.isEmpty() && questions.isEmpty()) {
            errors.add("No questions were found. Put each question on its own row, starting in column A.");
        }
        return new Result(questions, errors, headerSkipped);
    }

    /**
     * Only a row that reads like column titles counts as a heading, so a real first
     * question with a mistake is reported instead of being skipped without a word.
     */
    private static boolean isHeading(SheetReader.Row row) {
        String a = row.cell(0).toLowerCase(Locale.ROOT);
        String f = row.cell(5).toLowerCase(Locale.ROOT);
        return letterFromCode(row.cell(5)) == null && letterFromText(row) == null
                && (a.startsWith("question") || a.equals("q") || f.contains("answer") || f.contains("correct") || f.equals("key"));
    }

    /** Why this row can't be a question, or null when it's fine. */
    private String check(SheetReader.Row row) {
        String question = row.cell(0);
        if (question.isEmpty()) {
            return "the question (column A) is empty.";
        }
        if (question.length() > 5000) {
            return "the question is longer than 5000 characters.";
        }
        Set<String> seen = new HashSet<String>();
        for (int i = 1; i <= 4; i++) {
            String option = row.cell(i);
            String label = "option " + (char) ('A' + i - 1) + " (column " + (char) ('A' + i) + ")";
            if (option.isEmpty()) {
                return label + " is empty.";
            }
            if (option.length() > 500) {
                return label + " is longer than 500 characters.";
            }
            if (!seen.add(option.toLowerCase(Locale.ROOT))) {
                return "two options have the same text.";
            }
        }
        if (row.cell(5).isEmpty()) {
            return "the correct answer (column F) is empty.";
        }
        String byCode = letterFromCode(row.cell(5));
        String byText = letterFromText(row);
        if (byCode != null && byText != null && !byCode.equals(byText)) {
            return "the correct answer \"" + shorten(row.cell(5)) + "\" could mean option " + byCode
                    + " or the option whose text is \"" + shorten(row.cell(5)) + "\" (option " + byText
                    + "). Write the letter A-D instead.";
        }
        if (correctLetter(row) == null) {
            return "the correct answer \"" + shorten(row.cell(5)) + "\" is not A, B, C, D, 1-4 or one of the options.";
        }
        if (marks(row) < 0) {
            return "the marks \"" + shorten(row.cell(6)) + "\" must be a whole number from 1 to "
                    + ExamService.MAX_QUESTION_MARKS + ".";
        }
        return null;
    }

    private Question toQuestion(SheetReader.Row row) {
        return new Question(0, null, row.cell(0), row.cell(1), row.cell(2), row.cell(3), row.cell(4),
                correctLetter(row), marks(row));
    }

    /** "A".."D", "1".."4", "Option B", "(c)", or the exact text of one option. */
    private String correctLetter(SheetReader.Row row) {
        String byCode = letterFromCode(row.cell(5));
        return byCode != null ? byCode : letterFromText(row);
    }

    /** The answer written as a letter or option number: "B", "option b", "(B)", "2". */
    private static String letterFromCode(String answer) {
        Matcher m = LETTER.matcher(answer.toUpperCase(Locale.ROOT));
        if (m.matches()) {
            return m.group(1);
        }
        if (answer.matches("[1-4]")) {
            return String.valueOf((char) ('A' + Integer.parseInt(answer) - 1));
        }
        return null;
    }

    /** The answer written as the text of one of the options. */
    private static String letterFromText(SheetReader.Row row) {
        String answer = row.cell(5);
        for (int i = 1; i <= 4; i++) {
            if (row.cell(i).equalsIgnoreCase(answer)) {
                return String.valueOf((char) ('A' + i - 1));
            }
        }
        return null;
    }

    /** Marks from column G (1 when empty), or -1 when it's not a valid whole number. */
    private int marks(SheetReader.Row row) {
        String raw = row.cell(6);
        if (raw.isEmpty()) {
            return 1;
        }
        try {
            double d = Double.parseDouble(raw);
            if (d != Math.rint(d) || d < 1 || d > ExamService.MAX_QUESTION_MARKS) {
                return -1;
            }
            return (int) d;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String shorten(String s) {
        return s.length() > 40 ? s.substring(0, 37) + "..." : s;
    }
}
