package oes.dao.impl;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import oes.dao.UserDAO;
import oes.model.Admin;
import oes.model.Faculty;
import oes.model.Student;
import oes.model.User;
import oes.util.PasswordUtil;

/** Collections-backed user store: ConcurrentHashMap gives O(1) lookup by username at login. */
public class InMemoryUserDAO implements UserDAO {

    private final Map<String, User> users = new ConcurrentHashMap<String, User>();   // many request threads
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public InMemoryUserDAO() {
        seed();
    }

    /** Demo accounts so the app can be shown immediately. */
    private void seed() {
        save(new Admin(nextId(), "admin", PasswordUtil.hash("admin123"),
                "System Admin", "admin@oes.edu"));
        save(new Faculty(nextId(), "faculty", PasswordUtil.hash("faculty123"),
                "Dr. Demo Faculty", "faculty@oes.edu", "CSE"));
        save(new Student(nextId(), "student", PasswordUtil.hash("student123"),
                "Demo Student", "student@oes.edu", "CSE-001"));
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername().toLowerCase(), user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username.toLowerCase()));
    }

    @Override
    public boolean existsByUsername(String username) {
        return users.containsKey(username.toLowerCase());
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<User>(users.values());
    }

    @Override
    public int nextId() {
        return idCounter.getAndIncrement();
    }
    @Override
    public boolean existsByEmail(String email) {
        for (User u : users.values()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean existsByRollNo(String rollNo) {
        for (User u : users.values()) {
            if (u instanceof Student && ((Student) u).getRollNo().equalsIgnoreCase(rollNo)) {
                return true;
            }
        }
        return false;
    }

    /** User objects are immutable, so the stored one is replaced by a copy with the new hash. */
    @Override
    public void updatePassword(int userId, String passwordHash) {
        for (User u : users.values()) {
            if (u.getUserId() == userId) {
                User updated;
                if (u instanceof Student) {
                    Student s = (Student) u;
                    updated = new Student(u.getUserId(), u.getUsername(), passwordHash, u.getFullName(),
                            u.getEmail(), s.getRollNo(), s.getPhone(), s.getDepartment(), s.getSemester());
                } else if (u instanceof Faculty) {
                    updated = new Faculty(u.getUserId(), u.getUsername(), passwordHash,
                            u.getFullName(), u.getEmail(), ((Faculty) u).getDepartment());
                } else {
                    updated = new Admin(u.getUserId(), u.getUsername(), passwordHash, u.getFullName(), u.getEmail());
                }
                save(updated);
                return;
            }
        }
    }

    @Override
    public void updateStudentProfile(Student student) {
        save(student);   // keyed by username, so this replaces the stored copy
    }

    @Override
    public void updateStaffProfile(int userId, String fullName, String email, String department) {
        for (User u : users.values()) {
            if (u.getUserId() == userId) {
                if (u instanceof Faculty) {
                    String dept = department != null ? department : ((Faculty) u).getDepartment();
                    save(new Faculty(userId, u.getUsername(), u.getPasswordHash(), fullName, email, dept));
                } else {
                    save(new Admin(userId, u.getUsername(), u.getPasswordHash(), fullName, email));
                }
                return;
            }
        }
    }
}
