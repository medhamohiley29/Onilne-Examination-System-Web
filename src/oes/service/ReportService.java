package oes.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import oes.dao.DAOFactory;
import oes.dao.ExamDAO;
import oes.dao.ReportDAO;
import oes.exception.ValidationException;
import oes.model.ClassReport;
import oes.model.Exam;
import oes.model.ExamReport;
import oes.model.ReportAttempt;
import oes.model.Role;
import oes.model.User;

/**
 * Business-tier logic for reports. Faculty see their own exams and the classes they teach;
 * admins see everything. Nobody can read the attempts of an exam outside their reach.
 */
public class ReportService {

    private final ReportDAO reportDAO;
    private final ExamDAO examDAO;

    public ReportService() {
        this(DAOFactory.getReportDAO(), DAOFactory.getExamDAO());
    }

    public ReportService(ReportDAO reportDAO, ExamDAO examDAO) {
        this.reportDAO = reportDAO;
        this.examDAO = examDAO;
    }

    /** One summary per exam this person can see, newest exam first; exams with no attempts included. */
    public List<ExamReport> examReports(User user) {
        Map<String, ExamReport> byId = new HashMap<String, ExamReport>();
        for (ExamReport r : reportDAO.examReports()) {
            byId.put(r.getExamId(), r);
        }
        List<Exam> exams = user.getRole() == Role.ADMIN
                ? examDAO.getAllExams()
                : examDAO.getExamsByFaculty(String.valueOf(user.getUserId()));
        List<ExamReport> list = new ArrayList<ExamReport>();
        for (int i = exams.size() - 1; i >= 0; i--) {
            Exam e = exams.get(i);
            ExamReport r = byId.get(e.getExamId());
            list.add(r != null ? r : ExamReport.empty(e.getExamId(), e.getTitle(), e.getSubject()));
        }
        return list;
    }

    /** Totals across several exams, shown in the stat cards. */
    public ExamReport overall(List<ExamReport> reports) {
        int attempts = 0, passed = 0;
        double sum = 0, max = 0, min = 100;
        int[] bands = new int[4];
        for (ExamReport r : reports) {
            if (r.getAttempts() == 0) {
                continue;
            }
            attempts += r.getAttempts();
            passed += r.getPassed();
            sum += r.getAverage() * r.getAttempts();
            max = Math.max(max, r.getHighest());
            min = Math.min(min, r.getLowest());
            int[] b = r.getBands();
            for (int i = 0; i < 4; i++) {
                bands[i] += b[i];
            }
        }
        return attempts == 0 ? ExamReport.empty("", "All exams", "")
                : new ExamReport("", "All exams", "", attempts, 0, sum / attempts, max, min, passed, bands);
    }

    /** The report for one exam, checking this person may see it. */
    public ExamReport examReport(User user, String examId) throws ValidationException {
        requireCanView(user, examId);
        for (ExamReport r : examReports(user)) {
            if (r.getExamId().equals(examId)) {
                return r;
            }
        }
        throw new ValidationException("That exam was not found.");
    }

    public List<ReportAttempt> attempts(User user, String examId) throws ValidationException {
        requireCanView(user, examId);
        return reportDAO.attemptsForExam(examId);
    }

    public List<ClassReport> classReports(User user) {
        return reportDAO.classReports(user.getRole() == Role.ADMIN ? null : Integer.valueOf(user.getUserId()));
    }

    /**
     * The attempts at one exam as CSV for Excel. Cells starting with = + - @ are prefixed with '
     * so a student's name can't run as a formula when the file is opened (CSV injection).
     */
    public String toCsv(User user, String examId) throws ValidationException {
        ExamReport report = examReport(user, examId);
        StringBuilder b = new StringBuilder();
        b.append("Exam,").append(csv(report.getExamId() + " - " + report.getTitle())).append("\r\n");
        b.append("Attempts,").append(report.getAttempts()).append(",Average,").append(report.getAverageLabel())
         .append(",Pass rate,").append(report.getPassRateLabel()).append("\r\n\r\n");
        b.append("Attempt ID,Student,Roll No,Class,Score,Total,Percentage,Result,Submitted,Date\r\n");
        for (ReportAttempt a : attempts(user, examId)) {
            b.append("ATT-").append(a.getAttemptId()).append(',')
             .append(csv(a.getStudentName())).append(',')
             .append(csv(a.getRollNo())).append(',')
             .append(csv(a.getClassName())).append(',')
             .append(a.getScore()).append(',')
             .append(a.getTotalMarks()).append(',')
             .append(a.getPercentageLabel()).append(',')
             .append(a.getResult()).append(',')
             .append(a.isAutoSubmitted() ? "Automatically" : "By student").append(',')
             .append(csv(a.getDateTimeLabel())).append("\r\n");
        }
        return b.toString();
    }

    private void requireCanView(User user, String examId) throws ValidationException {
        Optional<Exam> exam = examId == null ? Optional.<Exam>empty() : examDAO.getExamById(examId);
        if (!exam.isPresent()) {
            throw new ValidationException("That exam was not found.");
        }
        if (user.getRole() != Role.ADMIN && !String.valueOf(user.getUserId()).equals(exam.get().getCreatedByFacultyId())) {
            throw new ValidationException("You can only see reports for exams you created.");
        }
    }

    private static String csv(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
