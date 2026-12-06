package oes.dao.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import oes.dao.CourseDAO;
import oes.dao.UserDAO;
import oes.model.ClassStudent;
import oes.model.CourseAssignment;
import oes.model.SchoolClass;
import oes.model.Student;
import oes.model.User;

/** Demo-mode classes and courses, kept in memory, with the same demo data as the database. */
public class InMemoryCourseDAO implements CourseDAO {

    private static final class ClassRow {
        final int id;
        final String name, department, semester;

        ClassRow(int id, String name, String department, String semester) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.semester = semester;
        }
    }

    private static final class Course {
        final int id, facultyId, classId;
        final String subject;

        Course(int id, int facultyId, int classId, String subject) {
            this.id = id;
            this.facultyId = facultyId;
            this.classId = classId;
            this.subject = subject;
        }
    }

    private final UserDAO users;
    private final Map<Integer, ClassRow> classes = new LinkedHashMap<Integer, ClassRow>();
    private final Map<Integer, Course> courses = new LinkedHashMap<Integer, Course>();
    private final Map<Integer, Integer> studentClass = new LinkedHashMap<Integer, Integer>();
    private int nextClassId = 1;
    private int nextCourseId = 1;

    public InMemoryCourseDAO(UserDAO users) {
        this.users = users;
        int cseA = createClass("CSE-A", "Computer Science & Engineering", "5");
        int cseB = createClass("CSE-B", "Computer Science & Engineering", "5");
        createClass("IT-A", "Information Technology", "3");
        for (User u : users.findAll()) {
            if (u.getUsername().equals("faculty")) {
                assign(u.getUserId(), cseA, "Java Programming");
                assign(u.getUserId(), cseB, "Java Programming");
                assign(u.getUserId(), cseA, "Data Structures");
            }
            if (u.getUsername().equals("student")) {
                studentClass.put(u.getUserId(), cseA);
            }
        }
    }

    @Override
    public synchronized List<SchoolClass> findAllClasses() {
        List<SchoolClass> list = new ArrayList<SchoolClass>();
        for (ClassRow c : classes.values()) {
            list.add(toClass(c));
        }
        list.sort(Comparator.comparing(SchoolClass::getName));
        return list;
    }

    @Override
    public synchronized Optional<SchoolClass> findClass(int classId) {
        ClassRow c = classes.get(classId);
        return c == null ? Optional.<SchoolClass>empty() : Optional.of(toClass(c));
    }

    @Override
    public synchronized int createClass(String name, String department, String semester) {
        int id = nextClassId++;
        classes.put(id, new ClassRow(id, name, department, semester));
        return id;
    }

    @Override
    public synchronized void deleteClass(int classId) {
        classes.remove(classId);
        courses.values().removeIf(c -> c.classId == classId);
        studentClass.values().removeIf(id -> id == classId);
    }

    @Override
    public synchronized List<CourseAssignment> findAssignments(Integer facultyId) {
        List<CourseAssignment> list = new ArrayList<CourseAssignment>();
        for (Course c : courses.values()) {
            ClassRow cls = classes.get(c.classId);
            if (cls != null && (facultyId == null || facultyId == c.facultyId)) {
                list.add(new CourseAssignment(c.id, c.facultyId, nameOf(c.facultyId), cls.id, cls.name,
                        cls.department, cls.semester, c.subject, countStudents(cls.id)));
            }
        }
        list.sort(Comparator.comparing(CourseAssignment::getClassName).thenComparing(CourseAssignment::getSubject));
        return list;
    }

    @Override
    public synchronized void assign(int facultyId, int classId, String subject) {
        int id = nextCourseId++;
        courses.put(id, new Course(id, facultyId, classId, subject));
    }

    @Override
    public synchronized void unassign(int assignmentId) {
        courses.remove(assignmentId);
    }

    @Override
    public synchronized List<ClassStudent> findStudents(Integer classId) {
        List<ClassStudent> list = new ArrayList<ClassStudent>();
        for (User u : users.findAll()) {
            if (u instanceof Student) {
                ClassStudent s = toStudent((Student) u);
                if (classId == null || s.getClassId() == classId) {
                    list.add(s);
                }
            }
        }
        list.sort(Comparator.comparing(ClassStudent::getRollNo));
        return list;
    }

    @Override
    public synchronized Optional<ClassStudent> findStudent(int userId) {
        for (User u : users.findAll()) {
            if (u.getUserId() == userId && u instanceof Student) {
                return Optional.of(toStudent((Student) u));
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized void setStudentClass(int userId, Integer classId) {
        if (classId == null) {
            studentClass.remove(userId);
        } else {
            studentClass.put(userId, classId);
        }
    }

    private SchoolClass toClass(ClassRow c) {
        return new SchoolClass(c.id, c.name, c.department, c.semester, countStudents(c.id));
    }

    private ClassStudent toStudent(Student s) {
        Integer classId = studentClass.get(s.getUserId());
        ClassRow cls = classId == null ? null : classes.get(classId);
        return new ClassStudent(s.getUserId(), s.getFullName(), s.getUsername(), s.getRollNo(), s.getEmail(),
                cls == null ? 0 : cls.id, cls == null ? "" : cls.name);
    }

    private int countStudents(int classId) {
        int n = 0;
        for (Integer id : studentClass.values()) {
            if (id == classId) {
                n++;
            }
        }
        return n;
    }

    private String nameOf(int userId) {
        for (User u : users.findAll()) {
            if (u.getUserId() == userId) {
                return u.getFullName();
            }
        }
        return "";
    }
}
