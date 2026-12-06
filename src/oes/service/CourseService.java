package oes.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import oes.dao.CourseDAO;
import oes.dao.DAOFactory;
import oes.dao.UserDAO;
import oes.exception.ValidationException;
import oes.model.ClassStudent;
import oes.model.CourseAssignment;
import oes.model.Faculty;
import oes.model.Role;
import oes.model.SchoolClass;
import oes.model.User;

/**
 * Business-tier logic for classes and courses. Admins create classes, assign faculty to
 * teach a subject to a class, and move students between classes. Faculty see their own courses
 * and the students in the classes they teach. The acting user is always passed in and checked.
 */
public class CourseService {

    /** Subjects offered (also the exam subjects). */
    public static final List<String> SUBJECTS = Collections.unmodifiableList(Arrays.asList(
            "Data Structures", "Java Programming", "Database Systems", "Operating Systems",
            "Computer Networks", "Software Engineering"));

    private final CourseDAO courseDAO;
    private final UserDAO userDAO;

    public CourseService() {
        this(DAOFactory.getCourseDAO(), DAOFactory.getUserDAO());
    }

    public CourseService(CourseDAO courseDAO, UserDAO userDAO) {
        this.courseDAO = courseDAO;
        this.userDAO = userDAO;
    }

    // ------------------------------------------------------------ classes
    public List<SchoolClass> listClasses() {
        return courseDAO.findAllClasses();
    }

    public SchoolClass requireClass(int classId) throws ValidationException {
        return courseDAO.findClass(classId)
                .orElseThrow(() -> new ValidationException("Choose a valid class."));
    }

    public SchoolClass createClass(User actor, String name, String department, String semester)
            throws ValidationException {
        requireAdmin(actor);
        String n = name == null ? "" : name.trim();
        String d = department == null ? "" : department.trim();
        String s = semester == null ? "" : semester.trim();
        if (!n.matches("[A-Za-z0-9][A-Za-z0-9 ._-]{0,39}")) {
            throw new ValidationException("Class name must be 1 to 40 letters, digits, spaces, '.', '_' or '-' (e.g. CSE-A).");
        }
        if (d.isEmpty() || d.length() > 80) {
            throw new ValidationException("Department is required (at most 80 characters).");
        }
        if (s.isEmpty() || s.length() > 10) {
            throw new ValidationException("Semester is required (at most 10 characters, e.g. 5).");
        }
        for (SchoolClass c : courseDAO.findAllClasses()) {
            if (c.getName().equalsIgnoreCase(n)) {
                throw new ValidationException("A class called " + c.getName() + " already exists.");
            }
        }
        return requireClass(courseDAO.createClass(n, d, s));
    }

    public void deleteClass(User actor, int classId) throws ValidationException {
        requireAdmin(actor);
        requireClass(classId);
        courseDAO.deleteClass(classId);
    }

    // ------------------------------------------------------------ courses
    public List<CourseAssignment> listAssignments() {
        return courseDAO.findAssignments(null);
    }

    /** The courses this faculty member teaches. */
    public List<CourseAssignment> coursesOf(User faculty) {
        return courseDAO.findAssignments(faculty.getUserId());
    }

    public void assign(User actor, int facultyId, int classId, String subject) throws ValidationException {
        requireAdmin(actor);
        Faculty faculty = null;
        for (User u : userDAO.findAll()) {
            if (u.getUserId() == facultyId && u instanceof Faculty) {
                faculty = (Faculty) u;
            }
        }
        if (faculty == null) {
            throw new ValidationException("Choose a faculty member.");
        }
        SchoolClass cls = requireClass(classId);
        if (subject == null || !SUBJECTS.contains(subject)) {
            throw new ValidationException("Choose a subject.");
        }
        for (CourseAssignment a : courseDAO.findAssignments(null)) {
            if (a.getClassId() == classId && a.getSubject().equals(subject)) {
                throw new ValidationException(cls.getName() + " is already taught " + subject + " by " + a.getFacultyName() + ".");
            }
        }
        courseDAO.assign(facultyId, classId, subject);
    }

    public void unassign(User actor, int assignmentId) throws ValidationException {
        requireAdmin(actor);
        courseDAO.unassign(assignmentId);
    }

    // ----------------------------------------------------------- students
    /** A class roster: admins see any class, faculty only classes they teach. */
    public List<ClassStudent> studentsOfClass(User actor, int classId) throws ValidationException {
        requireClass(classId);
        if (actor.getRole() != Role.ADMIN) {
            boolean teaches = false;
            for (CourseAssignment a : coursesOf(actor)) {
                teaches |= a.getClassId() == classId;
            }
            if (!teaches) {
                throw new ValidationException("You can only see the students of classes you teach.");
            }
        }
        return courseDAO.findStudents(classId);
    }

    /** All students with their class, for the admin; optionally only those matching a search. */
    public List<ClassStudent> listStudents(User actor, String search) throws ValidationException {
        requireAdmin(actor);
        List<ClassStudent> all = courseDAO.findStudents(null);
        String q = search == null ? "" : search.trim().toLowerCase();
        if (q.isEmpty()) {
            return all;
        }
        List<ClassStudent> matches = new ArrayList<ClassStudent>();
        for (ClassStudent s : all) {
            if (s.getFullName().toLowerCase().contains(q) || s.getRollNo().toLowerCase().contains(q)
                    || s.getUsername().toLowerCase().contains(q) || s.getClassName().toLowerCase().contains(q)) {
                matches.add(s);
            }
        }
        return matches;
    }

    /** Students not yet placed in a class (the admin's bell). */
    public List<ClassStudent> studentsWithoutClass() {
        List<ClassStudent> list = new ArrayList<ClassStudent>();
        for (ClassStudent s : courseDAO.findStudents(null)) {
            if (s.getClassId() == 0) {
                list.add(s);
            }
        }
        return list;
    }

    /** Admin moves a student to a class; classId 0 removes them from any class. */
    public void setStudentClass(User actor, int studentId, int classId) throws ValidationException {
        requireAdmin(actor);
        if (!courseDAO.findStudent(studentId).isPresent()) {
            throw new ValidationException("That student does not exist.");
        }
        if (classId > 0) {
            requireClass(classId);
        }
        courseDAO.setStudentClass(studentId, classId > 0 ? Integer.valueOf(classId) : null);
    }

    /** A newly registered student joins the class they picked. */
    public void joinClassAtRegistration(int studentId, int classId) throws ValidationException {
        requireClass(classId);
        courseDAO.setStudentClass(studentId, classId);
    }

    public Optional<ClassStudent> studentInfo(int studentId) {
        return courseDAO.findStudent(studentId);
    }

    private void requireAdmin(User actor) throws ValidationException {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new ValidationException("Only an administrator can do that.");
        }
    }
}
