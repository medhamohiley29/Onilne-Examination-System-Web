package oes.dao;

import java.util.List;

import oes.model.ClassReport;
import oes.model.ExamReport;
import oes.model.ReportAttempt;

/** Data-tier contract for result reports. The MySQL version does the counting with GROUP BY. */
public interface ReportDAO {

    /** One summary per exam that has at least one attempt (deleted exams are left out). */
    List<ExamReport> examReports();

    /** Every attempt at one exam, best score first. */
    List<ReportAttempt> attemptsForExam(String examId);

    /**
     * Class performance. With a facultyId: only the classes that person teaches, counting
     * only attempts at that person's exams. With null: every class and every attempt.
     */
    List<ClassReport> classReports(Integer facultyId);
}
