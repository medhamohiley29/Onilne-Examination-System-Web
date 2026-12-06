package oes.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import oes.dao.UserDAO;
import oes.exception.DuplicateUserException;
import oes.exception.InvalidCredentialsException;
import oes.exception.ValidationException;
import oes.model.Faculty;
import oes.model.Role;
import oes.model.Student;
import oes.model.User;
import oes.util.PasswordUtil;

/**
 * Business-tier logic for accounts: login, registration, profile and password changes.
 * Servlets never touch the DAO directly. Instances are shared by all request threads,
 * so this class keeps no per-user state; the logged-in user is always passed in.
 */
public class AuthService {

    public static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 200;
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ]{7,15}$");

    private final UserDAO userDAO;

    /** Makes the "is it free? -> take the next id -> save" sequence safe when two people register at once. */
    private final Object registrationLock = new Object();

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String password, Role role) throws InvalidCredentialsException {
        if (isBlank(username) || password == null || password.length() > MAX_PASSWORD_LENGTH || role == null) {
            throw new InvalidCredentialsException("Invalid username/password");
        }
        Optional<User> found = userDAO.findByUsername(username.trim());
        if (!found.isPresent()) {
            throw new InvalidCredentialsException("Invalid username/password");
        }
        User user = found.get();
        boolean passwordOk = user.getPasswordHash().equals(PasswordUtil.hash(password));
        boolean roleOk = user.getRole() == role;
        if (!passwordOk || !roleOk) {
            throw new InvalidCredentialsException("Invalid username/password");
        }
        return user;
    }

    public Student registerStudent(String fullName, String rollNo, String email,
                                   String username, String password, String confirm)
            throws ValidationException, DuplicateUserException {

        if (isBlank(fullName) || isBlank(rollNo) || isBlank(email) || isBlank(username)) {
            throw new ValidationException("All fields are required.");
        }
        validateName(fullName);
        validateRoll(rollNo);
        validateEmail(email);
        validateUsername(username);
        validateNewPassword(password);
        if (!password.equals(confirm)) {
            throw new ValidationException("Passwords do not match.");
        }

        synchronized (registrationLock) {
            requireFreeUsername(username);
            requireFreeEmail(email);
            requireFreeRoll(rollNo);
            Student student = new Student(userDAO.nextId(), username.trim(),
                    PasswordUtil.hash(password), fullName.trim(), email.trim(), rollNo.trim());
            userDAO.save(student);
            return student;
        }
    }

    /** Admin-only: creates a faculty account. The acting user is checked here, not only in the web tier. */
    public Faculty registerFaculty(User actingUser, String fullName, String email, String department,
                                   String username, String password)
            throws ValidationException, DuplicateUserException {

        if (actingUser == null || actingUser.getRole() != Role.ADMIN) {
            throw new ValidationException("Only an administrator can create faculty accounts.");
        }
        if (isBlank(fullName) || isBlank(email) || isBlank(department) || isBlank(username)) {
            throw new ValidationException("All fields are required.");
        }
        validateName(fullName);
        validateEmail(email);
        validateFacultyDepartment(department);
        validateUsername(username);
        validateNewPassword(password);

        synchronized (registrationLock) {
            requireFreeUsername(username);
            requireFreeEmail(email);
            Faculty faculty = new Faculty(userDAO.nextId(), username.trim(),
                    PasswordUtil.hash(password), fullName.trim(), email.trim(), department.trim());
            userDAO.save(faculty);
            return faculty;
        }
    }

    /**
     * Changes the password of a logged-in user after checking the current one.
     * The stored hash is re-read first, because the session's User copy may be stale.
     */
    public void changePassword(User user, String current, String newPassword, String confirm)
            throws ValidationException, InvalidCredentialsException {

        if (isBlank(current) || isBlank(newPassword) || isBlank(confirm)) {
            throw new ValidationException("All password fields are required.");
        }
        User stored = reload(user);
        if (!stored.getPasswordHash().equals(PasswordUtil.hash(current))) {
            throw new InvalidCredentialsException("Current password is incorrect.");
        }
        validateNewPassword(newPassword);
        if (!newPassword.equals(confirm)) {
            throw new ValidationException("New passwords do not match.");
        }
        if (newPassword.equals(current)) {
            throw new ValidationException("New password must be different from the current one.");
        }
        userDAO.updatePassword(stored.getUserId(), PasswordUtil.hash(newPassword));
    }

    /** Validates and saves a student's editable details, and returns the updated Student. */
    public Student updateStudentProfile(User user, String fullName, String rollNo, String email,
                                        String phone, String department, String semester)
            throws ValidationException, DuplicateUserException, InvalidCredentialsException {

        User stored = reload(user);
        if (!(stored instanceof Student)) {
            throw new ValidationException("This account is not a student account.");
        }
        Student current = (Student) stored;

        if (isBlank(fullName) || isBlank(rollNo) || isBlank(email)) {
            throw new ValidationException("Full name, roll number and email are required.");
        }
        validateName(fullName);
        validateRoll(rollNo);
        validateEmail(email);
        String phoneValue = phone == null ? "" : phone.trim();
        if (!phoneValue.isEmpty() && !PHONE.matcher(phoneValue).matches()) {
            throw new ValidationException("Enter a valid phone number (digits only, 7 to 15 long).");
        }
        String departmentValue = department == null ? "" : department.trim();
        if (departmentValue.length() > 80) {
            throw new ValidationException("Department must be at most 80 characters.");
        }
        String semesterValue = semester == null ? "" : semester.trim();
        if (semesterValue.length() > 10) {
            throw new ValidationException("Semester must be at most 10 characters (e.g. V or 5).");
        }

        synchronized (registrationLock) {
            if (!email.trim().equalsIgnoreCase(current.getEmail())) {
                requireFreeEmail(email);
            }
            if (!rollNo.trim().equalsIgnoreCase(current.getRollNo())) {
                requireFreeRoll(rollNo);
            }
            Student updated = new Student(current.getUserId(), current.getUsername(), current.getPasswordHash(),
                    fullName.trim(), email.trim(), rollNo.trim(), phoneValue, departmentValue, semesterValue);
            userDAO.updateStudentProfile(updated);
            return updated;
        }
    }

    /** Validates and saves a faculty or admin account's details; department applies to faculty only. */
    public User updateStaffProfile(User user, String fullName, String email, String department)
            throws ValidationException, DuplicateUserException, InvalidCredentialsException {

        User current = reload(user);
        if (current instanceof Student) {
            throw new ValidationException("This account is a student account.");
        }
        if (isBlank(fullName) || isBlank(email)) {
            throw new ValidationException("Full name and email are required.");
        }
        validateName(fullName);
        validateEmail(email);
        boolean isFaculty = current instanceof Faculty;
        if (isFaculty) {
            if (isBlank(department)) {
                throw new ValidationException("Department is required.");
            }
            validateFacultyDepartment(department);
        }

        synchronized (registrationLock) {
            if (!email.trim().equalsIgnoreCase(current.getEmail())) {
                requireFreeEmail(email);
            }
            String dept = isFaculty ? department.trim() : null;
            userDAO.updateStaffProfile(current.getUserId(), fullName.trim(), email.trim(), dept);
            return reload(current);
        }
    }

    /** All faculty accounts, for the admin screen. */
    public List<Faculty> listFaculty() {
        List<Faculty> faculty = new ArrayList<Faculty>();
        for (User u : userDAO.findAll()) {
            if (u instanceof Faculty) {
                faculty.add((Faculty) u);
            }
        }
        return faculty;
    }

    /** The current stored copy of this user. */
    public User reload(User user) throws InvalidCredentialsException {
        return userDAO.findByUsername(user.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Your account could not be found."));
    }

    // ---------------------------------------------------------------- rules
    private void validateName(String fullName) throws ValidationException {
        if (fullName.trim().length() > 100) {
            throw new ValidationException("Full name must be at most 100 characters.");
        }
    }

    private void validateRoll(String rollNo) throws ValidationException {
        if (rollNo.trim().length() > 30) {
            throw new ValidationException("Roll number must be at most 30 characters.");
        }
    }

    private void validateEmail(String email) throws ValidationException {
        if (email.trim().length() > 120 || !EMAIL.matcher(email.trim()).matches()) {
            throw new ValidationException("Enter a valid email address.");
        }
    }

    private void validateFacultyDepartment(String department) throws ValidationException {
        if (department.trim().length() > 60) {
            throw new ValidationException("Department must be at most 60 characters.");
        }
    }

    private void validateUsername(String username) throws ValidationException {
        int length = username.trim().length();
        if (length < 3 || length > 50) {
            throw new ValidationException("Username must be 3 to 50 characters.");
        }
    }

    private void validateNewPassword(String password) throws ValidationException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at most " + MAX_PASSWORD_LENGTH + " characters.");
        }
    }

    private void requireFreeUsername(String username) throws DuplicateUserException {
        if (userDAO.existsByUsername(username.trim())) {
            throw new DuplicateUserException("Username '" + username.trim() + "' is already taken.");
        }
    }

    private void requireFreeEmail(String email) throws DuplicateUserException {
        if (userDAO.existsByEmail(email.trim())) {
            throw new DuplicateUserException("Email '" + email.trim() + "' is already registered.");
        }
    }

    private void requireFreeRoll(String rollNo) throws DuplicateUserException {
        if (userDAO.existsByRollNo(rollNo.trim())) {
            throw new DuplicateUserException("Roll number '" + rollNo.trim() + "' is already registered.");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
