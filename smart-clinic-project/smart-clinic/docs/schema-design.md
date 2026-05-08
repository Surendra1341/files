# Smart Clinic Management System — Database Schema Design

## Overview

The Smart Clinic Management System uses **MySQL** as its relational database. The schema is designed to support multi-role access (Admin, Doctor, Patient) with clear foreign key relationships and stored procedures for reporting.

---

## Tables

### 1. `admins`
Stores administrator credentials for the admin portal.

| Column     | Type         | Constraints              |
|------------|--------------|--------------------------|
| id         | BIGINT       | PK, AUTO_INCREMENT       |
| name       | VARCHAR(100) | NOT NULL                 |
| email      | VARCHAR(150) | NOT NULL, UNIQUE         |
| password   | VARCHAR(255) | NOT NULL (BCrypt hashed) |
| role       | VARCHAR(50)  | DEFAULT 'ADMIN'          |
| created_at | DATETIME     | DEFAULT CURRENT_TIMESTAMP|

---

### 2. `doctors`
Stores doctor profiles managed by admins.

| Column         | Type         | Constraints                    |
|----------------|--------------|--------------------------------|
| id             | BIGINT       | PK, AUTO_INCREMENT             |
| name           | VARCHAR(100) | NOT NULL                       |
| email          | VARCHAR(150) | NOT NULL, UNIQUE               |
| password       | VARCHAR(255) | NOT NULL (BCrypt hashed)       |
| speciality     | VARCHAR(100) | NOT NULL                       |
| phone_number   | VARCHAR(20)  |                                |
| license_number | VARCHAR(50)  | UNIQUE                         |
| is_active      | TINYINT(1)   | DEFAULT 1                      |
| created_at     | DATETIME     | DEFAULT CURRENT_TIMESTAMP      |

---

### 3. `doctor_available_times`
Stores available time slots per doctor (one-to-many with doctors).

| Column         | Type        | Constraints                              |
|----------------|-------------|------------------------------------------|
| doctor_id      | BIGINT      | FK → doctors(id) ON DELETE CASCADE       |
| available_time | VARCHAR(10) | e.g., "09:00", "14:00"                  |

---

### 4. `patients`
Stores patient records for the patient portal.

| Column       | Type         | Constraints                    |
|--------------|--------------|--------------------------------|
| id           | BIGINT       | PK, AUTO_INCREMENT             |
| name         | VARCHAR(100) | NOT NULL                       |
| email        | VARCHAR(150) | NOT NULL, UNIQUE               |
| password     | VARCHAR(255) | NOT NULL (BCrypt hashed)       |
| phone_number | VARCHAR(20)  |                                |
| date_of_birth| DATE         |                                |
| gender       | VARCHAR(20)  |                                |
| address      | VARCHAR(255) |                                |
| blood_group  | VARCHAR(10)  |                                |
| is_active    | TINYINT(1)   | DEFAULT 1                      |
| created_at   | DATETIME     | DEFAULT CURRENT_TIMESTAMP      |

---

### 5. `appointments`
Links doctors and patients for scheduled appointments.

| Column           | Type         | Constraints                              |
|------------------|--------------|------------------------------------------|
| id               | BIGINT       | PK, AUTO_INCREMENT                       |
| doctor_id        | BIGINT       | FK → doctors(id) ON DELETE CASCADE       |
| patient_id       | BIGINT       | FK → patients(id) ON DELETE CASCADE      |
| appointment_time | DATETIME     | NOT NULL                                 |
| status           | VARCHAR(20)  | DEFAULT 'SCHEDULED' (SCHEDULED/COMPLETED/CANCELLED) |
| reason           | VARCHAR(500) |                                          |
| notes            | TEXT         |                                          |
| created_at       | DATETIME     | DEFAULT CURRENT_TIMESTAMP                |

---

### 6. `prescriptions`
Stores prescriptions issued by doctors for patients.

| Column          | Type         | Constraints                                    |
|-----------------|--------------|------------------------------------------------|
| id              | BIGINT       | PK, AUTO_INCREMENT                             |
| doctor_id       | BIGINT       | FK → doctors(id) ON DELETE CASCADE             |
| patient_id      | BIGINT       | FK → patients(id) ON DELETE CASCADE            |
| appointment_id  | BIGINT       | FK → appointments(id) ON DELETE SET NULL       |
| medication_name | VARCHAR(200) | NOT NULL                                       |
| dosage          | VARCHAR(100) |                                                |
| frequency       | VARCHAR(100) |                                                |
| duration        | VARCHAR(100) |                                                |
| instructions    | TEXT         |                                                |
| created_at      | DATETIME     | DEFAULT CURRENT_TIMESTAMP                      |

---

## Entity Relationship Diagram

```
admins (standalone — manages system)

doctors ─┬──< doctor_available_times
         │
         └──< appointments >── patients
                  │
                  └──< prescriptions
```

---

## Stored Procedures

### 1. `GetDailyAppointmentReportByDoctor(report_date DATE)`
Returns appointment counts per doctor for a given date, broken down by status.

```sql
CALL GetDailyAppointmentReportByDoctor('2025-05-10');
```

### 2. `GetDoctorWithMostPatientsByMonth(year INT, month INT)`
Returns the doctor who handled the most non-cancelled appointments in a specific month.

```sql
CALL GetDoctorWithMostPatientsByMonth(2025, 5);
```

### 3. `GetDoctorWithMostPatientsByYear(year INT)`
Returns the top doctor by total and unique patient count for a given year.

```sql
CALL GetDoctorWithMostPatientsByYear(2025);
```
