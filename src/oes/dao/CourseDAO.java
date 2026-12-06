package oes.dao;

import java.util.List;
import java.util.Optional;

import oes.model.ClassStudent;
import oes.model.CourseAssignment;
import oes.model.SchoolClass;

/** Data-tier contract for classes, course assignments and which class each student is in. */
public interface CourseDAO {

    /** All classes with their current student counts, by name. */
    List<SchoolClass> findAllClasses();

    Optional<SchoolClass> findClass(int classId);

    /** Creates a class and returns its new id. */
    int createClass(String name, String department, String semester);

    /** Deletes a class: its courses go too, and its students are left without a class. */
    void deleteClass(int classId);

    /** All courses, or only this faculty member's when facultyId is not null. */
    List<CourseAssignment> findAssignments(Integer facultyId);

    void assign(int facultyId, int classId, String subject);

    void unassign(int assignmentId);

    /** Students in one class, or all students when classId is null, by roll number. */
    List<ClassStudent> findStudents(Integer classId);

    Optional<ClassStudent> findStudent(int userId);

    /** Puts a student in a class; null removes them from any class. */
    void setStudentClass(int userId, Integer classId);
}
