-- ============================================================
-- Smart Clinic Management System - MySQL Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_clinic;
USE smart_clinic;

-- ─────────────────────────────────────────────
-- Table: admins
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS admins (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  DEFAULT 'ADMIN',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────────
-- Table: doctors
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctors (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    speciality      VARCHAR(100) NOT NULL,
    phone_number    VARCHAR(20),
    license_number  VARCHAR(50)  UNIQUE,
    is_active       TINYINT(1)   DEFAULT 1,
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────────
-- Table: doctor_available_times
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctor_available_times (
    doctor_id      BIGINT      NOT NULL,
    available_time VARCHAR(10) NOT NULL,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────
-- Table: patients
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS patients (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    phone_number  VARCHAR(20),
    date_of_birth DATE,
    gender        VARCHAR(20),
    address       VARCHAR(255),
    blood_group   VARCHAR(10),
    is_active     TINYINT(1)   DEFAULT 1,
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────────
-- Table: appointments
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS appointments (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id        BIGINT      NOT NULL,
    patient_id       BIGINT      NOT NULL,
    appointment_time DATETIME    NOT NULL,
    status           VARCHAR(20) DEFAULT 'SCHEDULED',
    reason           VARCHAR(500),
    notes            TEXT,
    created_at       DATETIME    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (doctor_id)  REFERENCES doctors(id)  ON DELETE CASCADE,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────
-- Table: prescriptions
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS prescriptions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id        BIGINT       NOT NULL,
    patient_id       BIGINT       NOT NULL,
    appointment_id   BIGINT,
    medication_name  VARCHAR(200) NOT NULL,
    dosage           VARCHAR(100),
    frequency        VARCHAR(100),
    duration         VARCHAR(100),
    instructions     TEXT,
    created_at       DATETIME     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (doctor_id)      REFERENCES doctors(id)      ON DELETE CASCADE,
    FOREIGN KEY (patient_id)     REFERENCES patients(id)     ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE SET NULL
);

-- ============================================================
-- STORED PROCEDURES
-- ============================================================

DELIMITER $$

-- ─────────────────────────────────────────────
-- Procedure 1: GetDailyAppointmentReportByDoctor
-- Returns appointment count per doctor for a specific date
-- ─────────────────────────────────────────────
DROP PROCEDURE IF EXISTS GetDailyAppointmentReportByDoctor$$
CREATE PROCEDURE GetDailyAppointmentReportByDoctor(IN report_date DATE)
BEGIN
    SELECT
        d.id                                      AS doctor_id,
        d.name                                    AS doctor_name,
        d.speciality,
        COUNT(a.id)                               AS total_appointments,
        SUM(CASE WHEN a.status = 'SCHEDULED'  THEN 1 ELSE 0 END) AS scheduled,
        SUM(CASE WHEN a.status = 'COMPLETED'  THEN 1 ELSE 0 END) AS completed,
        SUM(CASE WHEN a.status = 'CANCELLED'  THEN 1 ELSE 0 END) AS cancelled
    FROM doctors d
    LEFT JOIN appointments a
           ON d.id = a.doctor_id
          AND DATE(a.appointment_time) = report_date
    GROUP BY d.id, d.name, d.speciality
    ORDER BY total_appointments DESC;
END$$

-- ─────────────────────────────────────────────
-- Procedure 2: GetDoctorWithMostPatientsByMonth
-- Returns the doctor who handled the most appointments in a given month/year
-- ─────────────────────────────────────────────
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByMonth$$
CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(IN p_year INT, IN p_month INT)
BEGIN
    SELECT
        d.id             AS doctor_id,
        d.name           AS doctor_name,
        d.speciality,
        COUNT(a.id)      AS total_patients
    FROM doctors d
    JOIN appointments a ON d.id = a.doctor_id
    WHERE YEAR(a.appointment_time)  = p_year
      AND MONTH(a.appointment_time) = p_month
      AND a.status != 'CANCELLED'
    GROUP BY d.id, d.name, d.speciality
    ORDER BY total_patients DESC
    LIMIT 1;
END$$

-- ─────────────────────────────────────────────
-- Procedure 3: GetDoctorWithMostPatientsByYear
-- Returns the doctor with the most appointments in a given year
-- ─────────────────────────────────────────────
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByYear$$
CREATE PROCEDURE GetDoctorWithMostPatientsByYear(IN p_year INT)
BEGIN
    SELECT
        d.id             AS doctor_id,
        d.name           AS doctor_name,
        d.speciality,
        COUNT(a.id)      AS total_patients,
        COUNT(DISTINCT a.patient_id) AS unique_patients
    FROM doctors d
    JOIN appointments a ON d.id = a.doctor_id
    WHERE YEAR(a.appointment_time) = p_year
      AND a.status != 'CANCELLED'
    GROUP BY d.id, d.name, d.speciality
    ORDER BY total_patients DESC
    LIMIT 1;
END$$

DELIMITER ;
