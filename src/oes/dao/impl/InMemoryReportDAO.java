package oes.dao.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import oes.dao.CourseDAO;
import oes.dao.ExamDAO;
import oes.dao.ReportDAO;
import oes.model.ClassReport;
import oes.model.ClassStudent;
import oes.model.CourseAssignment;
import oes.model.Exam;
import oes.model.ExamAttempt;
import oes.model.ExamReport;
import oes.model.ReportAttempt;
import oes.model.SchoolClass;

/** Demo-mode reports: the same figures as the SQL version, worked out in Java. */
public class InMemoryReportDAO implements ReportDAO {

    private final InMemoryAttemptDAO attempts;
    private final ExamDAO exams;
    private final CourseDAO courses;

    public InMemoryReportDAO(InMemoryAttemptDAO attempts, ExamDAO exams, CourseDAO courses) {
        this.attempts = attempts;
        this.exams = exams;
        this.courses = courses;
    }

    @Override
    public List<ExamReport> examReports() {
        Map<String, List<ExamAttempt>> byExam = new LinkedHashMap<String, List<ExamAttempt>>();
        for (ExamAttempt a : attempts.findAll()) {
            if (a.getExamId() != null && exams.getExamById(a.getExamId()).isPresent()) {
                byExam.computeIfAbsent(a.getExamId(), k -> new ArrayList<ExamAttempt>()).add(a);
            }
        }
        List<ExamReport> list = new ArrayList<ExamReport>();
        for (Map.Entry<String, List<ExamAttempt>> e : byExam.entrySet()) {
            Exam exam = exams.getExamById(e.getKey()).get();
            List<ExamAttempt> rows = e.getValue();
            Set<Integer> students = new HashSet<Integer>();
            double sum = 0, max = 0, min = 100;
            int passed = 0;
            int[] bands = new int[4];
            for (ExamAttempt a : rows) {
                students.add(a.getStudentId());
                sum += a.getPercentage();
                max = Math.max(max, a.getPercentage());
                min = Math.min(min, a.getPercentage());
                passed += a.isPassed() ? 1 : 0;
                bands[band(a.getPercentage())]++;
            }
            list.add(new ExamReport(exam.getExamId(), exam.getTitle(), exam.getSubject(), rows.size(), students.size(),
                    sum / rows.size(), max, min, passed, bands));
        }
        return list;
    }

    @Override
    public List<ReportAttempt> attemptsForExam(String examId) {
        List<ReportAttempt> list = new ArrayList<ReportAttempt>();
        for (ExamAttempt a : attempts.findAll()) {
            if (examId.equals(a.getExamId())) {
                Optional<ClassStudent> s = courses.findStudent(a.getStudentId());
                list.add(new ReportAttempt(a.getAttemptId(), s.map(ClassStudent::getFullName).orElse("(deleted)"),
                        s.map(ClassStudent::getRollNo).orElse(""), s.map(ClassStudent::getClassName).orElse(""),
                        a.getScore(), a.getTotalMarks(), a.getPercentage(), a.getResult(), a.isAutoSubmitted(),
                        a.getAttemptedAt()));
            }
        }
        list.sort(Comparator.comparingDouble(ReportAttempt::getPercentage).reversed());
        return list;
    }

    @Override
    public List<ClassReport> classReports(Integer facultyId) {
        Set<Integer> taught = new HashSet<Integer>();
        if (facultyId != null) {
            for (CourseAssignment c : courses.findAssignments(facultyId)) {
                taught.add(c.getClassId());
            }
        }
        List<ClassReport> list = new ArrayList<ClassReport>();
        for (SchoolClass cls : courses.findAllClasses()) {
            if (facultyId != null && !taught.contains(cls.getClassId())) {
                continue;
            }
            Set<Integer> members = new HashSet<Integer>();
            for (ClassStudent s : courses.findStudents(cls.getClassId())) {
                members.add(s.getUserId());
            }
            int count = 0, passed = 0;
            double sum = 0;
            for (ExamAttempt a : attempts.findAll()) {
                if (members.contains(a.getStudentId()) && (facultyId == null || ownedBy(a.getExamId(), facultyId))) {
                    count++;
                    sum += a.getPercentage();
                    passed += a.isPassed() ? 1 : 0;
                }
            }
            list.add(new ClassReport(cls.getClassId(), cls.getName(), cls.getDepartment(), cls.getSemester(),
                    members.size(), count, count == 0 ? 0 : sum / count, passed));
        }
        return list;
    }

    private boolean ownedBy(String examId, int facultyId) {
        return examId != null && exams.getExamById(examId)
                .map(e -> String.valueOf(facultyId).equals(e.getCreatedByFacultyId())).orElse(false);
    }

    private static int band(double percentage) {
        return percentage < 40 ? 0 : percentage < 60 ? 1 : percentage < 80 ? 2 : 3;
    }
}
