package oes.web;

import oes.dao.DAOFactory;
import oes.service.AuthService;
import oes.service.CourseService;
import oes.service.ExamService;
import oes.service.PhotoService;
import oes.service.QuestionImportService;
import oes.service.ReportService;
import oes.service.ResultService;

/**
 * The single shared instance of each service. Tomcat runs one servlet object per mapping on
 * many threads, so services are stateless apart from AuthService's registration lock.
 */
final class Services {

    static final AuthService AUTH = new AuthService(DAOFactory.getUserDAO());
    static final ExamService EXAMS = new ExamService();
    static final ResultService RESULTS = new ResultService();
    static final PhotoService PHOTOS = new PhotoService();
    static final CourseService COURSES = new CourseService();
    static final ReportService REPORTS = new ReportService();
    static final QuestionImportService IMPORTER = new QuestionImportService();

    private Services() { }
}
