package oes.dao;

import java.util.List;
import java.util.Optional;

import oes.model.Student;
import oes.model.User;

/**
 * Data-tier contract for users. Phase-I uses an in-memory implementation;
 * Phase-II will add a JDBC implementation without changing the service tier.
 */
public interface UserDAO {

    void save(User user);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    boolean existsByRollNo(String rollNo);

    List<User> findAll();

    /** Next free id (stands in for AUTO_INCREMENT). */
    int nextId();

    /** Replaces the stored password hash of the user with this id. */
    void updatePassword(int userId, String passwordHash);

    /** Saves a student's editable details (name, email, roll no, phone, department, semester). */
    void updateStudentProfile(Student student);

    /** Saves a faculty or admin account's name and email; a non-null department also updates faculty. */
    void updateStaffProfile(int userId, String fullName, String email, String department);
}
