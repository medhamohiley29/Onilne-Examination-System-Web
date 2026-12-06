-- =====================================================================
--  Online Examination System (OES) - database schema, Phase-II (JDBC)
--  Target: MySQL 8.x (also runs on MariaDB 10.x)
--
--  Run once from a terminal:     mysql -u root -p < db/schema.sql
--  or in MySQL Workbench:        File > Open SQL Script > Run (lightning icon)
--
--  WARNING: this script DROPS and re-creates the oes_db tables, so running
--  it again wipes any exams/users you added and restores the demo data.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS oes_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE oes_db;

DROP TABLE IF EXISTS course_assignments;
DROP TABLE IF EXISTS user_photos;
DROP TABLE IF EXISTS exam_attempts;
DROP TABLE IF EXISTS question_options;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS exams;
DROP TABLE IF EXISTS faculty;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS classes;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- users: one row per account (Student, Faculty or Admin).
-- *_general_ci collation => username / email are case-insensitive unique,
-- which matches the in-memory DAO (it lower-cased usernames).
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL,
    password_hash  CHAR(64)     NOT NULL,            -- SHA-256 hex (see PasswordUtil)
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL,
    role           ENUM('STUDENT','FACULTY','ADMIN') NOT NULL,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- classes: a group of students who study together, e.g. CSE-A in semester 5.
-- ---------------------------------------------------------------------
CREATE TABLE classes (
    class_id    INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(40) NOT NULL,
    department  VARCHAR(80) NOT NULL,
    semester    VARCHAR(10) NOT NULL,
    CONSTRAINT uq_classes_name UNIQUE (name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Role-specific details live in their own tables, so users has no
-- nullable "roll_no / department" columns (keeps users in 3NF).
-- ---------------------------------------------------------------------
CREATE TABLE students (
    user_id     INT PRIMARY KEY,
    roll_no     VARCHAR(30) NOT NULL,
    phone       VARCHAR(20) NULL,          -- optional details edited on the Settings screen
    department  VARCHAR(80) NULL,
    semester    VARCHAR(10) NULL,
    class_id    INT NULL,                  -- the class the student belongs to
    CONSTRAINT uq_students_roll UNIQUE (roll_no),
    CONSTRAINT fk_students_class FOREIGN KEY (class_id)
        REFERENCES classes(class_id) ON DELETE SET NULL,
    CONSTRAINT fk_students_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE faculty (
    user_id     INT PRIMARY KEY,
    department  VARCHAR(60) NOT NULL,
    CONSTRAINT fk_faculty_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- exams: created by a Faculty OR Admin user (both share one dashboard),
-- so created_by references users, not faculty.
-- exam_id starts at 101 so the app can show "EX-101", "EX-102", ...
-- ---------------------------------------------------------------------
CREATE TABLE exams (
    exam_id           INT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(150) NOT NULL,
    subject           VARCHAR(80)  NOT NULL,
    duration_minutes  INT          NOT NULL,
    total_marks       INT          NOT NULL,
    status            ENUM('DRAFT','ACTIVE','CLOSED') NOT NULL DEFAULT 'ACTIVE',
    created_by        INT          NOT NULL,
    CONSTRAINT chk_exam_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_exam_marks    CHECK (total_marks > 0),
    CONSTRAINT fk_exams_creator FOREIGN KEY (created_by)
        REFERENCES users(user_id)
) ENGINE=InnoDB AUTO_INCREMENT=101;

-- ---------------------------------------------------------------------
-- course_assignments: which faculty teaches which subject to which class.
-- One teacher per subject per class; the student count comes from students.class_id.
-- ---------------------------------------------------------------------
CREATE TABLE course_assignments (
    assignment_id  INT AUTO_INCREMENT PRIMARY KEY,
    faculty_id     INT NOT NULL,
    class_id       INT NOT NULL,
    subject        VARCHAR(80) NOT NULL,
    CONSTRAINT uq_course_class_subject UNIQUE (class_id, subject),
    CONSTRAINT fk_courses_faculty FOREIGN KEY (faculty_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_courses_class FOREIGN KEY (class_id)
        REFERENCES classes(class_id) ON DELETE CASCADE
) ENGINE=InnoDB;


CREATE TABLE questions (
    question_id    INT AUTO_INCREMENT PRIMARY KEY,
    exam_id        INT  NOT NULL,
    question_text  TEXT NOT NULL,
    marks          INT  NOT NULL,
    CONSTRAINT chk_question_marks CHECK (marks > 0),
    CONSTRAINT fk_questions_exam FOREIGN KEY (exam_id)
        REFERENCES exams(exam_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- One row per answer option (instead of option_a..option_d columns).
-- is_correct marks the right answer; the DAO guarantees exactly one per
-- question, and UNIQUE(question_id, option_label) stops duplicate labels.
-- ---------------------------------------------------------------------
CREATE TABLE question_options (
    option_id     INT AUTO_INCREMENT PRIMARY KEY,
    question_id   INT          NOT NULL,
    option_label  CHAR(1)      NOT NULL,
    option_text   VARCHAR(500) NOT NULL,
    is_correct    BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT chk_option_label CHECK (option_label IN ('A','B','C','D')),
    CONSTRAINT uq_question_label UNIQUE (question_id, option_label),
    CONSTRAINT fk_options_question FOREIGN KEY (question_id)
        REFERENCES questions(question_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- exam_attempts: one row per submitted exam (the student's result history).
-- exam_title is kept as a copy on purpose: it is a historical record, so the
-- result still reads correctly if the exam is later renamed or deleted
-- (exam_id is then set to NULL instead of deleting the student's history).
-- attempt_id starts at 101 so the app can show "ATT-101", "ATT-102", ...
-- ---------------------------------------------------------------------
CREATE TABLE exam_attempts (
    attempt_id      INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT          NOT NULL,
    exam_id         INT          NULL,
    exam_title      VARCHAR(150) NOT NULL,
    score           INT          NOT NULL,
    total_marks     INT          NOT NULL,
    percentage      DECIMAL(5,2) NOT NULL,
    result          ENUM('PASSED','FAILED') NOT NULL,
    submission      ENUM('SUBMITTED','AUTO_SUBMITTED') NOT NULL DEFAULT 'SUBMITTED',
    attempted_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_attempt_score CHECK (score >= 0),
    CONSTRAINT fk_attempts_student FOREIGN KEY (student_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_attempts_exam FOREIGN KEY (exam_id)
        REFERENCES exams(exam_id) ON DELETE SET NULL,
    INDEX idx_attempts_student (student_id, attempted_at)
) ENGINE=InnoDB AUTO_INCREMENT=101;

-- ---------------------------------------------------------------------
-- user_photos: profile pictures, kept apart so loading a user never drags a
-- large image along. The web app re-encodes every upload to PNG before saving.
-- ---------------------------------------------------------------------
CREATE TABLE user_photos (
    user_id  INT PRIMARY KEY,
    image    MEDIUMBLOB NOT NULL,
    CONSTRAINT fk_photos_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
--  Demo data (same accounts and sample exam the in-memory version had)
--  Passwords are SHA-256 hashes of: admin123 / faculty123 / student123
-- =====================================================================
INSERT INTO users (user_id, username, password_hash, full_name, email, role) VALUES
 (1, 'admin',   '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Admin',     'admin@oes.edu',   'ADMIN'),
 (2, 'faculty', '27041f5856c7387a997252694afb048d1aa939228ffcdbd6285b979b8da20e7a', 'Dr. Demo Faculty', 'faculty@oes.edu', 'FACULTY'),
 (3, 'student', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'Demo Student',     'student@oes.edu', 'STUDENT');

INSERT INTO faculty  (user_id, department) VALUES (2, 'CSE');
INSERT INTO classes (class_id, name, department, semester) VALUES
 (1, 'CSE-A', 'Computer Science & Engineering', '5'),
 (2, 'CSE-B', 'Computer Science & Engineering', '5'),
 (3, 'IT-A',  'Information Technology', '3');

INSERT INTO students (user_id, roll_no, department, class_id) VALUES (3, 'CSE-001', 'Computer Science & Engineering', 1);

INSERT INTO course_assignments (faculty_id, class_id, subject) VALUES
 (2, 1, 'Java Programming'),
 (2, 2, 'Java Programming'),
 (2, 1, 'Data Structures');

INSERT INTO exams (exam_id, title, subject, duration_minutes, total_marks, status, created_by) VALUES
 (101, 'Java Fundamentals Test', 'Java Programming', 45, 50, 'ACTIVE', 2);

INSERT INTO questions (question_id, exam_id, question_text, marks) VALUES
 (1, 101, 'Which keyword is used to inherit a class in Java?', 25),
 (2, 101, 'What is the default value of a boolean variable in Java?', 25);

INSERT INTO question_options (question_id, option_label, option_text, is_correct) VALUES
 (1, 'A', 'implements',  FALSE),
 (1, 'B', 'extends',     TRUE),
 (1, 'C', 'inherits',    FALSE),
 (1, 'D', 'instanceof',  FALSE),
 (2, 'A', 'true',        FALSE),
 (2, 'B', 'false',       TRUE),
 (2, 'C', '0',           FALSE),
 (2, 'D', 'null',        FALSE);
