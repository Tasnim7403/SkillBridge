
CREATE DATABASE IF NOT EXISTS skillbridge
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE skillbridge;

-- 1. Table des étudiants
CREATE TABLE IF NOT EXISTS student (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20),
    university VARCHAR(150),
    bio TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 2. Table des compétences
CREATE TABLE IF NOT EXISTS skill (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
    );

-- 3. Table des offres de compétences
CREATE TABLE IF NOT EXISTS offer (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     student_id INT NOT NULL,
                                     skill_id INT NOT NULL,
                                     description TEXT,
                                     status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(student_id, skill_id),
    FOREIGN KEY (student_id) REFERENCES student(id),
    FOREIGN KEY (skill_id) REFERENCES skill(id)
    );

-- 4. Table des demandes de compétences
CREATE TABLE IF NOT EXISTS skill_request (
                                             id INT AUTO_INCREMENT PRIMARY KEY,
                                             student_id INT NOT NULL,
                                             skill_id INT NOT NULL,
                                             description TEXT,
                                             status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(student_id, skill_id),
    FOREIGN KEY (student_id) REFERENCES student(id),
    FOREIGN KEY (skill_id) REFERENCES skill(id)
    );

-- 5. Table des disponibilités
CREATE TABLE IF NOT EXISTS availability (
                                            id INT AUTO_INCREMENT PRIMARY KEY,
                                            student_id INT NOT NULL,
                                            day_of_week TINYINT NOT NULL,
                                            start_time TIME NOT NULL,
                                            end_time TIME NOT NULL,
                                            is_active BOOLEAN DEFAULT TRUE,
                                            CHECK (day_of_week BETWEEN 1 AND 7),
    CHECK (end_time > start_time),
    FOREIGN KEY (student_id) REFERENCES student(id)
    );

-- 6. Table des séances d'échange
CREATE TABLE IF NOT EXISTS skill_session (
                                             id INT AUTO_INCREMENT PRIMARY KEY,
                                             offer_id INT NOT NULL,
                                             request_id INT NOT NULL,
                                             session_date DATE NOT NULL,
                                             start_time TIME NOT NULL,
                                             end_time TIME NOT NULL,
                                             status ENUM('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED')
    DEFAULT 'PENDING',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_time > start_time),
    FOREIGN KEY (offer_id) REFERENCES offer(id),
    FOREIGN KEY (request_id) REFERENCES skill_request(id),
    INDEX idx_session_date (session_date)
    );

-- 7. Table des évaluations
CREATE TABLE IF NOT EXISTS evaluation (
                                          id INT AUTO_INCREMENT PRIMARY KEY,
                                          session_id INT NOT NULL,
                                          evaluator_student_id INT NOT NULL,
                                          evaluatee_student_id INT NOT NULL,
                                          rating TINYINT NOT NULL,
                                          comment TEXT,
                                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                          CHECK (rating BETWEEN 1 AND 5),
    CHECK (evaluator_student_id <> evaluatee_student_id),
    UNIQUE(session_id, evaluator_student_id),
    FOREIGN KEY (session_id) REFERENCES skill_session(id),
    FOREIGN KEY (evaluator_student_id) REFERENCES student(id),
    FOREIGN KEY (evaluatee_student_id) REFERENCES student(id)
    );
